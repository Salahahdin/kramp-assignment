package org.webrys.upstream.mock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.webrys.sim.MockBehaviour;
import org.webrys.upstream.PricingClient;
import org.webrys.upstream.model.PricingInfo;

@Service
public class MockPricingClient implements PricingClient {

    private final MockBehaviour mockBehaviour;
    private final int latencyMs;
    private final double reliability;

    public MockPricingClient(
            MockBehaviour mockBehaviour,
            @Value("${aggregator.mocks.pricing.latency-ms}") int latencyMs,
            @Value("${aggregator.mocks.pricing.reliability}") double reliability
    ) {
        this.mockBehaviour = mockBehaviour;
        this.latencyMs = latencyMs;
        this.reliability = reliability;
    }

    @Override
    public PricingInfo getPricing(String productId, String market, String customerId) {
        mockBehaviour.execute("pricing-service", latencyMs, reliability);

        String currency = market.endsWith("PL") ? "PLN" : "EUR";
        String finalPrice = (customerId == null || customerId.isBlank()) ? "120.00" : "108.00";
        return new PricingInfo(currency, finalPrice);
    }
}
