package com.wealth.bff.client;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.admin.DatabaseCopyJobSettingsDto;

// Asks the BSS to copy the main database into the standby, on the cron set on the Environment screen (blank: WEALTH_DATABASE_COPY_CRON, then the shipped default, hourly at minute 7).
// Once a minute (fixedDelay) the BFF reads the saved cron (shared service key); the copy itself runs when the cron's next time has passed, so it is followed to the minute, not polled hourly.
// The BSS does the copy; the BFF only starts it. A failed call is logged once and tried again at the next tick. Without WEALTH_SERVICE_KEY nothing runs.
@Component
public class DatabaseCopyJob {

	private static final KarthiLogger LOGGER = new KarthiLogger(DatabaseCopyJob.class);
	private static final ZoneId ZONE = ZoneId.of(WealthConstants.DATABASE_COPY_TIME_ZONE);

	private final WealthFeignClient feignClient;
	private final String envCron;
	private final String serviceKey;
	private boolean failing;

	private String activeCron;
	private ZonedDateTime nextRun;

	public DatabaseCopyJob(WealthFeignClient feignClient, @Value("${WEALTH_DATABASE_COPY_CRON:0 7 * * * *}") String envCron,
			@Value("${WEALTH_SERVICE_KEY:}") String serviceKey) {
		this.feignClient = feignClient;
		this.envCron = envCron == null ? "" : envCron;
		this.serviceKey = serviceKey == null ? "" : serviceKey;
	}

	@Scheduled(fixedDelay = WealthConstants.BROKER_TICK_MILLIS, initialDelay = WealthConstants.BROKER_TICK_FIRST_DELAY_MILLIS)
	public void tick() {
		if (serviceKey.isEmpty()) {
			return;
		}
		ZonedDateTime now = ZonedDateTime.now(ZONE);
		String cron = currentCron();
		if (!cron.equals(activeCron) || nextRun == null) {
			activeCron = cron;
			nextRun = CronExpression.parse(cron).next(now);
			return;
		}
		if (now.isBefore(nextRun)) {
			return;
		}
		nextRun = CronExpression.parse(cron).next(now);
		try {
			feignClient.internalDatabaseCopy(serviceKey);
			failing = false;
		} catch (RuntimeException e) {
			if (!failing) {
				failing = true;
				LOGGER.warn("The database copy tick could not reach the BSS (" + e.getClass().getSimpleName() + "); trying again next time");
			}
		}
	}

	// The screen's cron when it is set and valid, else the env cron, else the shipped default.
	private String currentCron() {
		String saved = savedCron();
		if (!saved.isEmpty() && CronExpression.isValidExpression(saved)) {
			return saved;
		}
		return CronExpression.isValidExpression(envCron.trim()) ? envCron.trim() : WealthConstants.DATABASE_COPY_DEFAULT_CRON;
	}

	private String savedCron() {
		try {
			ResponseEntity<ApiResponse<DatabaseCopyJobSettingsDto, Void>> answer = feignClient.internalDatabaseCopyCron(serviceKey);
			DatabaseCopyJobSettingsDto saved = answer.getBody() == null ? null : answer.getBody().getData();
			return saved == null || saved.getCron() == null ? "" : saved.getCron().trim();
		} catch (RuntimeException e) {
			LOGGER.warn("The database copy job cron could not be read from the BSS (" + e.getClass().getSimpleName() + "); the env cron is used");
			return "";
		}
	}
}
