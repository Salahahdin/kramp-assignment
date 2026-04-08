package org.webrys.upstream.mock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.webrys.sim.MockBehaviour;
import org.webrys.upstream.AvailabilityClient;
import org.webrys.upstream.model.AvailabilityInfo;

@Service
public class MockAvailabilityClient implements AvailabilityClient {

    private final MockBehaviour mockBehaviour;
    private final int latencyMs;
    private final double reliability;

    public MockAvailabilityClient(
            MockBehaviour mockBehaviour,
            @Value("${aggregator.mocks.availability.latency-ms}") int latencyMs,
            @Value("${aggregator.mocks.availability.reliability}") double reliability
    ) {
        this.mockBehaviour = mockBehaviour;
        this.latencyMs = latencyMs;
        this.reliability = reliability;
    }

    @Override
    public AvailabilityInfo getAvailability(String productId, String market) {
        mockBehaviour.execute("availability-service", latencyMs, reliability);
        return new AvailabilityInfo(32);
    }
}
