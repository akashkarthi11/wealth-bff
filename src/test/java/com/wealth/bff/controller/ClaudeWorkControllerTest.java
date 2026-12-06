package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.claudework.ClaudeWorkAddRequestDto;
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

	private static ClaudeWorkAddRequestDto request(String instruction) {
		ClaudeWorkAddRequestDto request = new ClaudeWorkAddRequestDto();
		request.setInstruction(instruction);
		return request;
	}

	@Test
	void anAddIsForwardedWithTheCallersTokenAndAddress() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ClaudeWorkAddRequestDto request = request("Count the failed imports");
		ApiResponse<ClaudeWorkResultDto.Item, Void> body = new ApiResponse<>();
		when(feign.claudeWorkAdd("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, new ClaudeWorkController(feign).add("Bearer t", request).getBody());
	}

	@Test
	void anEmptyOrTooLongInstructionNeverReachesTheBss() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		when(feign.claudeWorkAdd(any(), any(), any())).thenReturn(ResponseEntity.ok(new ApiResponse<>()));
		ClaudeWorkController controller = new ClaudeWorkController(feign);

		for (ClaudeWorkAddRequestDto bad : new ClaudeWorkAddRequestDto[] { null, request(null), request("  "), request("x".repeat(1001)) }) {
			assertEquals(BaseError.CLAUDE_WORK_INVALID, assertThrows(KarthiException.class, () -> controller.add("Bearer t", bad)).getMessage());
		}
		verify(feign, never()).claudeWorkAdd(any(), any(), any());
		controller.add("Bearer t", request("x".repeat(1000)));
		verify(feign).claudeWorkAdd(any(), any(), any());
	}
}
