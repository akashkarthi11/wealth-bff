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
		StockEvidenceTasklet job = new StockEvidenceTasklet(feign, "the-service-key");

		job.execute();
		job.execute();

		verify(feign, times(2)).internalEvidenceRunDue("the-service-key");
	}

	@Test
	void withoutTheServiceKeyNothingIsCalled() {
		WealthFeignClient feign = mock(WealthFeignClient.class);

		new StockEvidenceTasklet(feign, "").execute();
		new StockEvidenceTasklet(feign, null).execute();

		verify(feign, never()).internalEvidenceRunDue(any());
	}

	@Test
	void aBssThatCannotBeReachedNeverThrowsAndTheNextTickTriesAgain() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		when(feign.internalEvidenceRunDue(any())).thenThrow(new IllegalStateException("bss down"));
		StockEvidenceTasklet job = new StockEvidenceTasklet(feign, "the-service-key");

		assertDoesNotThrow(() -> job.execute());
		assertDoesNotThrow(() -> job.execute());

		verify(feign, times(2)).internalEvidenceRunDue("the-service-key");
	}
}
