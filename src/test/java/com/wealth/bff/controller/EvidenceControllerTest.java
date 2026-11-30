package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.model.dto.advisor.EvidenceDto;
import com.wealth.common.model.dto.advisor.EvidenceRunDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class EvidenceControllerTest {

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	@Test
	void everyCallIsForwardedWithTheTokenAndTheCallerIp() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<EvidenceRunDto, Void> run = new ApiResponse<>();
		ApiResponse<EvidenceDto, Void> list = new ApiResponse<>();
		when(feign.evidenceCollect("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(run));
		when(feign.evidenceStatus("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(run));
		when(feign.evidenceList("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(list));
		EvidenceController controller = new EvidenceController(feign);

		assertEquals(run, controller.collect("Bearer t").getBody());
		assertEquals(run, controller.status("Bearer t").getBody());
		assertEquals(list, controller.list("Bearer t").getBody());
		verify(feign).evidenceCollect("Bearer t", "203.0.113.5");
	}
}
