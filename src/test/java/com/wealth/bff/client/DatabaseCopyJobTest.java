package com.wealth.bff.client;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.common.generic.ApiResponse;
import com.wealth.common.model.dto.admin.DatabaseCopyJobSettingsDto;

class DatabaseCopyJobTest {

	private static final String EVERY_SECOND = "* * * * * *";
	private static final String DAILY_AT_THREE = "0 0 3 * * *";

	private final WealthFeignClient feign = mock(WealthFeignClient.class);

	private DatabaseCopyJob job(String envCron, String serviceKey) {
		return new DatabaseCopyJob(feign, envCron, serviceKey);
	}

	private void bssCron(String cron) {
		bssSettings(true, cron);
	}

	private void bssSettings(boolean enabled, String cron) {
		ApiResponse<DatabaseCopyJobSettingsDto, Void> body = new ApiResponse<>();
		DatabaseCopyJobSettingsDto dto = new DatabaseCopyJobSettingsDto();
		dto.setEnabled(enabled);
		dto.setCron(cron);
		body.setData(dto);
		when(feign.internalDatabaseCopyCron("the-service-key")).thenReturn(ResponseEntity.ok(body));
	}

	@Test
	void withoutTheServiceKeyNothingIsCalled() throws InterruptedException {
		DatabaseCopyJob job = job(EVERY_SECOND, "");
		job.tick();
		Thread.sleep(1_100);
		job.tick();
		verify(feign, never()).internalDatabaseCopy(any());
		verify(feign, never()).internalDatabaseCopyCron(any());
	}

	@Test
	void theEnvCronDecidesWhenThereIsNoSavedCronTheFirstTickOnlySetsTheNextTimeAndALaterTickRunsTheCopy() throws InterruptedException {
		bssCron("");
		DatabaseCopyJob job = job(EVERY_SECOND, "the-service-key");

		job.tick();
		verify(feign, never()).internalDatabaseCopy(any());
		Thread.sleep(1_100);
		job.tick();

		verify(feign, times(1)).internalDatabaseCopy("the-service-key");
	}

	@Test
	void theCronSavedOnTheScreenWinsOverTheEnvCron() throws InterruptedException {
		bssCron(DAILY_AT_THREE);
		DatabaseCopyJob job = job(EVERY_SECOND, "the-service-key");

		job.tick();
		Thread.sleep(1_100);
		job.tick();

		verify(feign, never()).internalDatabaseCopy(any());
	}

	@Test
	void aBlankOrInvalidSavedCronAndAnUnreachableBssFallBackToTheEnvCron() throws InterruptedException {
		for (String saved : new String[] { "", "not a cron" }) {
			bssCron(saved);
			DatabaseCopyJob job = job(EVERY_SECOND, "the-service-key");
			job.tick();
			Thread.sleep(1_100);
			job.tick();
		}
		when(feign.internalDatabaseCopyCron(any())).thenThrow(new IllegalStateException("bss down"));
		DatabaseCopyJob down = job(EVERY_SECOND, "the-service-key");
		down.tick();
		Thread.sleep(1_100);
		down.tick();

		verify(feign, times(3)).internalDatabaseCopy("the-service-key");
	}

	@Test
	void aDisabledJobNeverCallsTheCopyEvenPastItsCronTime() throws InterruptedException {
		bssSettings(false, EVERY_SECOND);
		DatabaseCopyJob job = job(EVERY_SECOND, "the-service-key");

		job.tick();
		Thread.sleep(1_100);
		job.tick();

		verify(feign, never()).internalDatabaseCopy(any());
	}

	@Test
	void anInvalidEnvCronFallsBackToTheShippedDefaultAndDoesNotThrow() {
		assertDoesNotThrow(() -> job("garbage", "").tick());
	}

	@Test
	void aBssThatCannotBeReachedForTheCopyItselfNeverThrowsAndTheNextTickTriesAgain() throws InterruptedException {
		when(feign.internalDatabaseCopy(any())).thenThrow(new IllegalStateException("bss down"));
		DatabaseCopyJob job = job(EVERY_SECOND, "the-service-key");
		job.tick();
		Thread.sleep(1_100);
		assertDoesNotThrow(() -> job.tick());
		Thread.sleep(1_100);
		assertDoesNotThrow(() -> job.tick());
	}

	@Test
	void theAgentRowPullRunsEveryTickEvenWhenTheCopyIsSwitchedOffAndAFailureNeverThrows() {
		bssSettings(false, "");
		when(feign.internalDatabasePullAgent(any())).thenThrow(new IllegalStateException("bss down"));
		DatabaseCopyJob job = job(EVERY_SECOND, "the-service-key");
		assertDoesNotThrow(() -> job.tick());
		assertDoesNotThrow(() -> job.tick());
		verify(feign, times(2)).internalDatabasePullAgent("the-service-key");
		verify(feign, never()).internalDatabaseCopy(any());
	}
}
