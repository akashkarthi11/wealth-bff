package com.wealth.bff.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.logger.KarthiLogger;

// Once a minute, asks the BSS to run the nightly interest job when it is due. The BSS decides (02:00 India time has passed and today's run is not taken yet) and accrues the interest of every user's accounts
// through yesterday. The BFF only starts the tick with the shared service key. fixedDelay means a slow BSS never gets two ticks at once. Without WEALTH_SERVICE_KEY it does nothing.
@Component
public class InterestJob {

	private static final KarthiLogger LOGGER = new KarthiLogger(InterestJob.class);

	private final WealthFeignClient feignClient;
	private final String serviceKey;
	private boolean failing;

	public InterestJob(WealthFeignClient feignClient, @Value("${WEALTH_SERVICE_KEY:}") String serviceKey) {
		this.feignClient = feignClient;
		this.serviceKey = serviceKey == null ? "" : serviceKey;
	}

	@Scheduled(fixedDelay = WealthConstants.BROKER_TICK_MILLIS, initialDelay = WealthConstants.BROKER_TICK_FIRST_DELAY_MILLIS)
	public void tick() {
		if (serviceKey.isEmpty()) {
			return;
		}
		try {
			feignClient.internalInterestRunDue(serviceKey);
			failing = false;
		} catch (RuntimeException e) {
			if (!failing) {
				failing = true;
				LOGGER.warn("The interest tick could not reach the BSS (" + e.getClass().getSimpleName() + "); trying again in a minute");
			}
		}
	}
}
