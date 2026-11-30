package com.wealth.bff.client;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

class GmailSyncJobTest {

	@Test
	void everyTickAsksTheBssWithTheServiceKey() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		GmailSyncJob job = new GmailSyncJob(feign, "the-service-key");

		job.tick();
		job.tick();

		verify(feign, times(2)).internalGmailSyncDue("the-service-key");
	}

	@Test
	void withoutTheServiceKeyNothingIsCalled() {
		WealthFeignClient feign = mock(WealthFeignClient.class);

		new GmailSyncJob(feign, "").tick();
		new GmailSyncJob(feign, null).tick();

		verify(feign, never()).internalGmailSyncDue(any());
	}

	@Test
	void aBssThatCannotBeReachedNeverThrowsAndTheNextTickTriesAgain() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		when(feign.internalGmailSyncDue(any())).thenThrow(new IllegalStateException("bss down"));
		GmailSyncJob job = new GmailSyncJob(feign, "the-service-key");

		assertDoesNotThrow(job::tick);
		assertDoesNotThrow(job::tick);

		verify(feign, times(2)).internalGmailSyncDue("the-service-key");
	}
}
