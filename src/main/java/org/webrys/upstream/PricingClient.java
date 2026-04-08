package org.webrys.upstream;

import org.webrys.upstream.model.PricingInfo;

public interface PricingClient {
    PricingInfo getPricing(String productId, String market, String customerId);
}
