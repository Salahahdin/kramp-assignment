package org.webrys.upstream;

import org.webrys.upstream.model.CustomerInfo;

public interface CustomerClient {
    CustomerInfo getCustomer(String customerId, String market);
}
