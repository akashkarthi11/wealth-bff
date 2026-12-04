package com.wealth.bff.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.wealth.common.logger.KarthiLogger;

// Every hour (WEALTH_DATABASE_COPY_CRON, minute 7 by default), asks the BSS to copy the main database into the standby. The BSS does the copy; the BFF only starts it with the shared service key.
// A failed call is logged once and tried again at the next hour. Without WEALTH_SERVICE_KEY it does nothing.
@Component
public class DatabaseCopyJob {

	private static final KarthiLogger LOGGER = new KarthiLogger(DatabaseCopyJob.class);

	private final WealthFeignClient feignClient;
	private final String serviceKey;
	private boolean failing;

	public DatabaseCopyJob(WealthFeignClient feignClient, @Value("${WEALTH_SERVICE_KEY:}") String serviceKey) {
		this.feignClient = feignClient;
		this.serviceKey = serviceKey == null ? "" : serviceKey;
	}

	@Scheduled(cron = "${WEALTH_DATABASE_COPY_CRON:0 7 * * * *}")
	public void tick() {
		if (serviceKey.isEmpty()) {
			return;
		}
		try {
			feignClient.internalDatabaseCopy(serviceKey);
			failing = false;
		} catch (RuntimeException e) {
			if (!failing) {
				failing = true;
				LOGGER.warn("The database copy tick could not reach the BSS (" + e.getClass().getSimpleName() + "); trying again next hour");
			}
		}
	}
}
