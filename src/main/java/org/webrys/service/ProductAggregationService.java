package org.webrys.service;

import org.springframework.stereotype.Service;
import org.webrys.dto.AggregatedProductResponse;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductAggregationService {

    public AggregatedProductResponse aggregate(String productId, String market, String customerId) {
        validateInput(productId, market);

        List<String> warnings = new ArrayList<>();
        var catalog = new AggregatedProductResponse.CatalogData(
                "Bearing " + productId,
                "Durable component",
                market
        );

        var price = new AggregatedProductResponse.PriceData(true, "PLN", "120.00");
        var availability = new AggregatedProductResponse.AvailabilityData(true, 32);

        boolean personalized = customerId != null && !customerId.isBlank();
        var customer = personalized
                ? new AggregatedProductResponse.CustomerData(customerId, true, "dealer")
                : new AggregatedProductResponse.CustomerData(null, false, "standard");

        return new AggregatedProductResponse(
                productId,
                market,
                catalog,
                price,
                availability,
                customer,
                warnings
        );
    }

    private void validateInput(String productId, String market) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("productId must not be empty");
        }
        if (market == null || market.isBlank()) {
            throw new IllegalArgumentException("market must not be empty");
        }
        if (!market.matches("^[a-z]{2}-[A-Z]{2}$")) {
            throw new IllegalArgumentException("market must match format xx-YY, e.g. pl-PL");
        }
    }
}
