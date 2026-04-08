package org.webrys.dto;

import java.util.List;

public record AggregatedProductResponse(
        String productId,
        String market,
        CatalogData catalog,
        PriceData price,
        AvailabilityData availability,
        CustomerData customer,
        List<String> warnings
) {
    public record CatalogData(
            String name,
            String description,
            String language
    ) {}

    public record PriceData(
            boolean available,
            String currency,
            String finalPrice
    ) {}

    public record AvailabilityData(
            boolean known,
            Integer stockLevel
    ) {}

    public record CustomerData(
            String customerId,
            boolean personalized,
            String segment
    ) {}
}
