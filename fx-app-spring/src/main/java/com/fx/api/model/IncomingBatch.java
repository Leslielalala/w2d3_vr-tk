package com.fx.api.model;

import java.time.Instant;
import java.util.List;

/** Body sent by fx-orchestrator to POST /api/feed/rates. */
public record IncomingBatch(long batchId, Instant generatedAt, List<IncomingRate> rates) {
}
