package org.webrys.upstream;

import org.webrys.upstream.model.AvailabilityInfo;

public interface AvailabilityClient {
    AvailabilityInfo getAvailability(String productId, String market);
}
