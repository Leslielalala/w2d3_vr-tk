package com.fx.api.model;

/** One rate tick inside an orchestrator batch. */
public record IncomingRate(String base, String quote, double rate) {
}
