package com.fx.api.service;

import com.fx.api.model.FeedAck;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class OrchestratorClient {

    private static final Logger log = LoggerFactory.getLogger(OrchestratorClient.class);

    private final RestTemplate http;
    private final String orchestratorBaseUrl;

    public OrchestratorClient(RestTemplate http,
            @Value("${fx.orchestrator.url}") String orchestratorBaseUrl) {
        this.http = http;
        this.orchestratorBaseUrl = trimSlash(orchestratorBaseUrl);
    }

    public void acknowledge(long batchId, boolean accepted) {
        String status = accepted ? "ACCEPTED" : "DECLINED";
        try {
            http.postForEntity(orchestratorBaseUrl + "/api/feed/ack", new FeedAck(batchId, status), Void.class);
        } catch (RuntimeException ex) {
            log.warn("Failed to ACK batch {} with status {}: {}", batchId, status, rootCause(ex));
        }
    }

    private static String trimSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    private static String rootCause(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null && c.getCause() != c) {
            c = c.getCause();
        }
        return c.getClass().getSimpleName() + ": " + c.getMessage();
    }
}
