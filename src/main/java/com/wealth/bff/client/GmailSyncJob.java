package com.wealth.bff.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.logger.KarthiLogger;

// Once a minute, asks the BSS to start the Gmail read (alerts and statements) for the users who are due. The BSS holds the mailbox tokens and decides who is due (the user's switch and interval,
// the admin's on/off); the BFF only starts the tick with the shared service key. The BSS does the reading in the background and answers at once. fixedDelay means a slow BSS never gets
// two ticks at once. Without WEALTH_SERVICE_KEY it does nothing.
@Component
public class GmailSyncJob {

	private static final KarthiLogger LOGGER = new KarthiLogger(GmailSyncJob.class);

	private final WealthFeignClient feignClient;
	private final String serviceKey;
	private boolean failing;

	public GmailSyncJob(WealthFeignClient feignClient, @Value("${WEALTH_SERVICE_KEY:}") String serviceKey) {
		this.feignClient = feignClient;
		this.serviceKey = serviceKey == null ? "" : serviceKey;
	}

	@Scheduled(fixedDelay = WealthConstants.BROKER_TICK_MILLIS, initialDelay = WealthConstants.BROKER_TICK_FIRST_DELAY_MILLIS)
	public void tick() {
		if (serviceKey.isEmpty()) {
			return;
		}
		try {
			feignClient.internalGmailSyncDue(serviceKey);
			failing = false;
		} catch (RuntimeException e) {
			if (!failing) {
				failing = true;
				LOGGER.warn("The Gmail read tick could not reach the BSS (" + e.getClass().getSimpleName() + "); trying again in a minute");
			}
		}
	}
}
