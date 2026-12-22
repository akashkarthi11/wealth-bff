package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.jobs.JobProfileDto;
import com.wealth.common.model.dto.jobs.JobResumeRequestDto;
import com.wealth.common.model.dto.jobs.JobSearchDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class JobsControllerTest {

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	private static JobProfileDto profile(String role) {
		JobProfileDto p = new JobProfileDto();
		p.setTargetRole(role);
		return p;
	}

	@Test
	void getAndClearAreForwardedWithTheCallersTokenAndAddress() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<JobSearchDto, Void> body = new ApiResponse<>();
		when(feign.jobsGet("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.jobsClear("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));

		JobsController controller = new JobsController(feign);
		assertEquals(body, controller.get("Bearer t").getBody());
		assertEquals(body, controller.clear("Bearer t").getBody());
	}

	@Test
	void aValidSaveIsForwarded() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		JobProfileDto request = profile("Java Developer");
		ApiResponse<JobSearchDto, Void> body = new ApiResponse<>();
		when(feign.jobsSave("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, new JobsController(feign).save("Bearer t", request).getBody());
	}

	@Test
	void aBadSaveNeverReachesTheBss() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		JobsController controller = new JobsController(feign);
		assertThrows(KarthiException.class, () -> controller.save("Bearer t", null));
		assertThrows(KarthiException.class, () -> controller.save("Bearer t", profile(" ")));
		assertThrows(KarthiException.class, () -> controller.save("Bearer t", profile("x".repeat(101))));
		JobProfileDto many = profile("Analyst");
		many.setSkills(Collections.nCopies(31, "Java"));
		assertThrows(KarthiException.class, () -> controller.save("Bearer t", many));
		JobProfileDto longPlace = profile("Analyst");
		longPlace.setLocations(List.of("y".repeat(101)));
		assertThrows(KarthiException.class, () -> controller.save("Bearer t", longPlace));
		verify(feign, never()).jobsSave(any(), any(), any());
	}

	@Test
	void aResumeThatIsEmptyOrTooBigNeverReachesTheBss() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		JobsController controller = new JobsController(feign);
		assertThrows(KarthiException.class, () -> controller.parseResume("Bearer t", new JobResumeRequestDto()));
		JobResumeRequestDto big = new JobResumeRequestDto();
		big.setContentBase64("A".repeat(3_000_001));
		assertThrows(KarthiException.class, () -> controller.parseResume("Bearer t", big));
		verify(feign, never()).jobsResumeParse(any(), any(), any());
	}

	@Test
	void hideIsForwardedForAValidIdAndRefusedOtherwise() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		com.wealth.common.model.dto.IdRequestDto request = new com.wealth.common.model.dto.IdRequestDto();
		request.setId("22222222-2222-2222-2222-222222222222");
		ApiResponse<JobSearchDto, Void> body = new ApiResponse<>();
		when(feign.jobsHide("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(body));
		JobsController controller = new JobsController(feign);
		assertEquals(body, controller.hide("Bearer t", request).getBody());
		com.wealth.common.model.dto.IdRequestDto bad = new com.wealth.common.model.dto.IdRequestDto();
		bad.setId("short");
		assertThrows(KarthiException.class, () -> controller.hide("Bearer t", bad));
		assertThrows(KarthiException.class, () -> controller.hide("Bearer t", null));
	}

	@Test
	void alertsFetchIsForwardedWithTheCallersTokenAndAddress() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<com.wealth.common.model.dto.jobs.JobAlertResultDto, Void> body = new ApiResponse<>();
		when(feign.jobsAlertsFetch("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, new JobsController(feign).fetchAlerts("Bearer t").getBody());
	}
}
