package org.webrys.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.webrys.dto.AggregatedProductResponse;
import org.webrys.service.ProductAggregationService;

@RestController
@RequestMapping("/api/v1/products")
public class ProductAggregationController {

    private final ProductAggregationService aggregationService;

    public ProductAggregationController(ProductAggregationService aggregationService) {
        this.aggregationService = aggregationService;
    }

    @GetMapping("/{productId}")
    public AggregatedProductResponse getProduct(
            @PathVariable String productId,
            @RequestParam String market,
            @RequestParam(required = false) String customerId
    ) {
        return aggregationService.aggregate(productId, market, customerId);
    }
}
