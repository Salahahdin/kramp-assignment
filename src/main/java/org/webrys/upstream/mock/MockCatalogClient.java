package org.webrys.upstream.mock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.webrys.sim.MockBehaviour;
import org.webrys.upstream.CatalogClient;
import org.webrys.upstream.model.CatalogInfo;

@Service
public class MockCatalogClient implements CatalogClient {

    private final MockBehaviour mockBehaviour;
    private final int latencyMs;
    private final double reliability;

    public MockCatalogClient(
            MockBehaviour mockBehaviour,
            @Value("${aggregator.mocks.catalog.latency-ms}") int latencyMs,
            @Value("${aggregator.mocks.catalog.reliability}") double reliability
    ) {
        this.mockBehaviour = mockBehaviour;
        this.latencyMs = latencyMs;
        this.reliability = reliability;
    }

    @Override
    public CatalogInfo getCatalog(String productId, String market) {
        mockBehaviour.execute("catalog-service", latencyMs, reliability);
        return new CatalogInfo(
                "Bearing " + productId,
                "Durable component for agricultural machinery",
                market
        );
    }
}
