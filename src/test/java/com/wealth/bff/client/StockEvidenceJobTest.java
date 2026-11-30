package com.wealth.bff.client;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

class StockEvidenceJobTest {

	@Test
	void everyTickAsksTheBssWithTheServiceKey() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		StockEvidenceJob job = new StockEvidenceJob(feign, "the-service-key");

		job.tick();
		job.tick();

		verify(feign, times(2)).internalEvidenceRunDue("the-service-key");
	}

	@Test
	void withoutTheServiceKeyNothingIsCalled() {
		WealthFeignClient feign = mock(WealthFeignClient.class);

		new StockEvidenceJob(feign, "").tick();
		new StockEvidenceJob(feign, null).tick();

		verify(feign, never()).internalEvidenceRunDue(any());
	}

	@Test
	void aBssThatCannotBeReachedNeverThrowsAndTheNextTickTriesAgain() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		when(feign.internalEvidenceRunDue(any())).thenThrow(new IllegalStateException("bss down"));
		StockEvidenceJob job = new StockEvidenceJob(feign, "the-service-key");

		assertDoesNotThrow(job::tick);
		assertDoesNotThrow(job::tick);

		verify(feign, times(2)).internalEvidenceRunDue("the-service-key");
	}
}
