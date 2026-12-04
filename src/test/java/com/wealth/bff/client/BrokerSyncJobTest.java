package com.wealth.bff.client;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

class BrokerSyncJobTest {

	@Test
	void everyTickAsksTheBssWithTheServiceKey() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		BrokerSyncTasklet job = new BrokerSyncTasklet(feign, "the-service-key");

		job.execute();
		job.execute();

		verify(feign, times(2)).internalBrokerSyncDue("the-service-key");
	}

	@Test
	void withoutTheServiceKeyNothingIsCalled() {
		WealthFeignClient feign = mock(WealthFeignClient.class);

		new BrokerSyncTasklet(feign, "").execute();
		new BrokerSyncTasklet(feign, null).execute();

		verify(feign, never()).internalBrokerSyncDue(any());
	}

	@Test
	void aBssThatCannotBeReachedNeverThrowsAndTheNextTickTriesAgain() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		when(feign.internalBrokerSyncDue(any())).thenThrow(new IllegalStateException("bss down"));
		BrokerSyncTasklet job = new BrokerSyncTasklet(feign, "the-service-key");

		assertDoesNotThrow(() -> job.execute());
		assertDoesNotThrow(() -> job.execute());

		verify(feign, times(2)).internalBrokerSyncDue("the-service-key");
	}
}
