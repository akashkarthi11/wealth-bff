package com.wealth.bff.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.logger.KarthiLogger;

// Once a minute, asks the BSS to run the daily stock evidence job when it is due. The BSS decides (the job is on, a weekday, the admin's start time has passed, today's run not taken yet) and
// runs the steps in order in the background: the Angel One price history of every held share, then the evidence collection (NSE statements, announcements, technical figures). The BFF only
// starts the tick with the shared service key. fixedDelay means a slow BSS never gets two ticks at once. Without WEALTH_SERVICE_KEY it does nothing.
@Component
public class StockEvidenceJob {

	private static final KarthiLogger LOGGER = new KarthiLogger(StockEvidenceJob.class);

	private final WealthFeignClient feignClient;
	private final String serviceKey;
	private boolean failing;

	public StockEvidenceJob(WealthFeignClient feignClient, @Value("${WEALTH_SERVICE_KEY:}") String serviceKey) {
		this.feignClient = feignClient;
		this.serviceKey = serviceKey == null ? "" : serviceKey;
	}

	@Scheduled(fixedDelay = WealthConstants.BROKER_TICK_MILLIS, initialDelay = WealthConstants.BROKER_TICK_FIRST_DELAY_MILLIS)
	public void tick() {
		if (serviceKey.isEmpty()) {
			return;
		}
		try {
			feignClient.internalEvidenceRunDue(serviceKey);
			failing = false;
		} catch (RuntimeException e) {
			if (!failing) {
				failing = true;
				LOGGER.warn("The stock evidence tick could not reach the BSS (" + e.getClass().getSimpleName() + "); trying again in a minute");
			}
		}
	}
}
