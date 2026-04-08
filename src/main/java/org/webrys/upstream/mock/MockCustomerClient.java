package org.webrys.upstream.mock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.webrys.sim.MockBehaviour;
import org.webrys.upstream.CustomerClient;
import org.webrys.upstream.model.CustomerInfo;

@Service
public class MockCustomerClient implements CustomerClient {

    private final MockBehaviour mockBehaviour;
    private final int latencyMs;
    private final double reliability;

    public MockCustomerClient(
            MockBehaviour mockBehaviour,
            @Value("${aggregator.mocks.customer.latency-ms}") int latencyMs,
            @Value("${aggregator.mocks.customer.reliability}") double reliability
    ) {
        this.mockBehaviour = mockBehaviour;
        this.latencyMs = latencyMs;
        this.reliability = reliability;
    }

    @Override
    public CustomerInfo getCustomer(String customerId, String market) {
        mockBehaviour.execute("customer-service", latencyMs, reliability);
        return new CustomerInfo(customerId, "dealer");
    }
}
