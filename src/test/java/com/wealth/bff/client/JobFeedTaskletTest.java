package com.wealth.bff.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.ResponseEntity;

import com.wealth.common.generic.ApiResponse;
import com.wealth.common.model.dto.jobs.JobFeedBatchDto;
import com.wealth.common.model.dto.jobs.JobFeedPostingDto;
import com.wealth.common.model.dto.jobs.JobFeedTargetDto;

class JobFeedTaskletTest {

	private static final String KEY = "service-key-for-tests";

	private WealthFeignClient feign;
	private AdzunaClient feed;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		feed = mock(AdzunaClient.class);
		when(feed.configured()).thenReturn(true);
	}

	private static JobFeedTargetDto target(String what, String place) {
		JobFeedTargetDto t = new JobFeedTargetDto();
		t.setWhat(what);
		t.setPlace(place);
		return t;
	}

	private static JobFeedPostingDto posting(String id) {
		JobFeedPostingDto p = new JobFeedPostingDto();
		p.setSourceId(id);
		p.setTitle("T" + id);
		p.setUrl("https://x.test/" + id);
		return p;
	}

	private void targets(JobFeedTargetDto... list) {
		ApiResponse<List<JobFeedTargetDto>, Void> body = new ApiResponse<>();
		body.setData(List.of(list));
		when(feign.internalJobFeedTargets(KEY)).thenReturn(ResponseEntity.ok(body));
	}

	private static ResponseEntity<ApiResponse<Integer, Void>> stored(int n) {
		ApiResponse<Integer, Void> body = new ApiResponse<>();
		body.setData(n);
		return ResponseEntity.ok(body);
	}

	@Test
	void eachSearchIsRunAndItsPostingsAreHandedToTheBss() {
		targets(target("Java Developer", "Chennai"), target("Analyst", ""));
		when(feed.search("Java Developer", "Chennai")).thenReturn(List.of(posting("1"), posting("2")));
		when(feed.search("Analyst", "")).thenReturn(List.of());
		when(feign.internalJobFeedIngest(eq(KEY), any())).thenReturn(stored(2));

		new JobFeedTasklet(feign, feed, KEY, 0).execute();

		ArgumentCaptor<JobFeedBatchDto> batch = ArgumentCaptor.forClass(JobFeedBatchDto.class);
		verify(feign, times(1)).internalJobFeedIngest(eq(KEY), batch.capture());
		assertEquals("Java Developer", batch.getValue().getWhat());
		assertEquals("Chennai", batch.getValue().getPlace());
		assertEquals(2, batch.getValue().getPostings().size());
	}

	@Test
	void withoutTheServiceKeyOrTheFeedKeyNothingIsAsked() {
		new JobFeedTasklet(feign, feed, "", 0).execute();
		when(feed.configured()).thenReturn(false);
		new JobFeedTasklet(feign, feed, KEY, 0).execute();
		verify(feign, never()).internalJobFeedTargets(any());
	}

	@Test
	void aRefusalFromTheFeedEndsTheRunAndTheBssBeingDownIsSurvived() {
		targets(target("A", ""), target("B", ""));
		when(feed.search("A", "")).thenThrow(new AdzunaClient.StopRunException("The job feed answered 429"));
		new JobFeedTasklet(feign, feed, KEY, 0).execute();
		verify(feed, never()).search(eq("B"), any());
		verify(feign, never()).internalJobFeedIngest(any(), any());

		when(feign.internalJobFeedTargets(KEY)).thenThrow(new IllegalStateException("down"));
		new JobFeedTasklet(feign, feed, KEY, 0).execute();
	}
}
