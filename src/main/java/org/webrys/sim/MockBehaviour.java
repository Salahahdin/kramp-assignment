package org.webrys.sim;

import org.springframework.stereotype.Component;
import org.webrys.exception.UpstreamServiceException;

import java.util.concurrent.ThreadLocalRandom;

@Component
public class MockBehaviour {

    public void execute(String serviceName, int latencyMs, double reliability) {
        try {
            Thread.sleep(latencyMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new UpstreamServiceException(serviceName + " interrupted");
        }

        double draw = ThreadLocalRandom.current().nextDouble();
        if (draw > reliability) {
            throw new UpstreamServiceException(serviceName + " unavailable");
        }
    }
}
