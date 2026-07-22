package com.fx.api.service;

import com.fx.api.model.IncomingBatch;
import com.fx.api.model.IncomingRate;
import com.fx.api.repo.RateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class FeedService {

    private static final Logger log = LoggerFactory.getLogger(FeedService.class);

    private final RateRepository rates;
    private final AcceptingState acceptingState;
    private final OrchestratorClient orchestrator;

    public FeedService(RateRepository rates, AcceptingState acceptingState, OrchestratorClient orchestrator) {
        this.rates = rates;
        this.acceptingState = acceptingState;
        this.orchestrator = orchestrator;
    }

    public void handle(IncomingBatch batch) {
        boolean accepting = acceptingState.isAccepting();
        if (!accepting) {
            log.info("Feed batch {} declined because ACCEPTING is OFF", batch.batchId());
            orchestrator.acknowledge(batch.batchId(), false);
            return;
        }

        int stored = 0;
        for (IncomingRate tick : batch.rates()) {
            String base = tick.base().toUpperCase(Locale.ROOT);
            String quote = tick.quote().toUpperCase(Locale.ROOT);
            stored += rates.insert(base, quote, tick.rate());
        }

        log.info("Feed batch {} stored {} rates", batch.batchId(), stored);
        orchestrator.acknowledge(batch.batchId(), true);
    }
}
