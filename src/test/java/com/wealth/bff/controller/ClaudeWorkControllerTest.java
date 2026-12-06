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
import com.wealth.common.model.dto.claudework.ClaudeWorkResultDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class ClaudeWorkControllerTest {

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	@Test
	void theListIsForwardedWithTheCallersTokenAndAddress() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<ClaudeWorkResultDto, Void> body = new ApiResponse<>();
		when(feign.claudeWorkList("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, new ClaudeWorkController(feign).list("Bearer t").getBody());
		verify(feign).claudeWorkList("Bearer t", "203.0.113.5");
	}
}
