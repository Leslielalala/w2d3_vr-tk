package com.fx.api.model;

/** Body posted back to fx-orchestrator /api/feed/ack. */
public record FeedAck(long batchId, String status) {
}
