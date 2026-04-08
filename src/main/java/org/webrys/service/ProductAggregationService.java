package org.webrys.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.webrys.dto.AggregatedProductResponse;
import org.webrys.exception.CatalogUnavailableException;
import org.webrys.upstream.AvailabilityClient;
import org.webrys.upstream.CatalogClient;
import org.webrys.upstream.CustomerClient;
import org.webrys.upstream.PricingClient;
import org.webrys.upstream.model.AvailabilityInfo;
import org.webrys.upstream.model.CatalogInfo;
import org.webrys.upstream.model.CustomerInfo;
import org.webrys.upstream.model.PricingInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

@Service
public class ProductAggregationService {

    private final CatalogClient catalogClient;
    private final PricingClient pricingClient;
    private final AvailabilityClient availabilityClient;
    private final CustomerClient customerClient;
    private final Executor aggregationExecutor;
    private final long timeoutMs;

    public ProductAggregationService(
            CatalogClient catalogClient,
            PricingClient pricingClient,
            AvailabilityClient availabilityClient,
            CustomerClient customerClient,
            Executor aggregationExecutor,
            @Value("${aggregator.timeout-ms}") long timeoutMs
    ) {
        this.catalogClient = catalogClient;
        this.pricingClient = pricingClient;
        this.availabilityClient = availabilityClient;
        this.customerClient = customerClient;
        this.aggregationExecutor = aggregationExecutor;
        this.timeoutMs = timeoutMs;
    }

    public AggregatedProductResponse aggregate(String productId, String market, String customerId) {
        validateInput(productId, market);

        List<String> warnings = Collections.synchronizedList(new ArrayList<>());

        CompletableFuture<CatalogInfo> catalogFuture = CompletableFuture
                .supplyAsync(() -> catalogClient.getCatalog(productId, market), aggregationExecutor)
                .orTimeout(timeoutMs, TimeUnit.MILLISECONDS);

        CompletableFuture<Optional<PricingInfo>> pricingFuture = CompletableFuture
                .supplyAsync(() -> pricingClient.getPricing(productId, market, customerId), aggregationExecutor)
                .orTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                .handle((value, ex) -> optionalOrWarning(value, ex, warnings, "Pricing unavailable"));

        CompletableFuture<Optional<AvailabilityInfo>> availabilityFuture = CompletableFuture
                .supplyAsync(() -> availabilityClient.getAvailability(productId, market), aggregationExecutor)
                .orTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                .handle((value, ex) -> optionalOrWarning(value, ex, warnings, "Stock unknown"));

        CompletableFuture<Optional<CustomerInfo>> customerFuture = (customerId == null || customerId.isBlank())
                ? CompletableFuture.completedFuture(Optional.empty())
                : CompletableFuture
                  .supplyAsync(() -> customerClient.getCustomer(customerId, market), aggregationExecutor)
                  .orTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                  .handle((value, ex) -> optionalOrWarning(value, ex, warnings, "Customer context unavailable"));

        CatalogInfo catalogInfo;
        try {
            catalogInfo = catalogFuture.join();
        } catch (CompletionException ex) {
            throw new CatalogUnavailableException("Catalog service is required", ex.getCause());
        }

        Optional<PricingInfo> pricingInfo = pricingFuture.join();
        Optional<AvailabilityInfo> availabilityInfo = availabilityFuture.join();
        Optional<CustomerInfo> customerInfo = customerFuture.join();

        AggregatedProductResponse.CatalogData catalogData = new AggregatedProductResponse.CatalogData(
                catalogInfo.name(),
                catalogInfo.description(),
                catalogInfo.language()
        );

        AggregatedProductResponse.PriceData priceData = pricingInfo
                .map(p -> new AggregatedProductResponse.PriceData(true, p.currency(), p.finalPrice()))
                .orElseGet(() -> new AggregatedProductResponse.PriceData(false, null, null));

        AggregatedProductResponse.AvailabilityData availabilityData = availabilityInfo
                .map(a -> new AggregatedProductResponse.AvailabilityData(true, a.stockLevel()))
                .orElseGet(() -> new AggregatedProductResponse.AvailabilityData(false, null));

        AggregatedProductResponse.CustomerData customerData = customerInfo
                .map(c -> new AggregatedProductResponse.CustomerData(c.customerId(), true, c.segment()))
                .orElseGet(() -> new AggregatedProductResponse.CustomerData(null, false, "standard"));

        return new AggregatedProductResponse(
                productId,
                market,
                catalogData,
                priceData,
                availabilityData,
                customerData,
                List.copyOf(warnings)
        );
    }

    private <T> Optional<T> optionalOrWarning(T value, Throwable ex, List<String> warnings, String warning) {
        if (ex != null) {
            warnings.add(warning);
            return Optional.empty();
        }
        return Optional.ofNullable(value);
    }

    private void validateInput(String productId, String market) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("ProductId must not be empty");
        }
        if (market == null || market.isBlank()) {
            throw new IllegalArgumentException("Market must not be empty");
        }
        if (!market.matches("^[a-z]{2}-[A-Z]{2}$")) {
            throw new IllegalArgumentException("Market must match format xx-YY, e.g. pl-PL");
        }
    }
}
