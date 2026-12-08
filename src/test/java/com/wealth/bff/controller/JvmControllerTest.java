package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.model.dto.admin.JvmCompactDto;
import com.wealth.common.model.dto.admin.JvmStatusDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class JvmControllerTest {

	private WealthFeignClient feign;
	private JvmController controller;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		controller = new JvmController(feign);
		RequestHeaderUtil.setIp("203.0.113.5");
	}

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	@Test
	void statusIsForwardedWithTheTokenAndTheCallerIp() {
		ApiResponse<JvmStatusDto, Void> body = new ApiResponse<>();
		when(feign.jvmStatus("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.status("Bearer t").getBody());
	}

	@Test
	void compactIsForwardedOnceWithTheTokenAndTheCallerIp() {
		ApiResponse<JvmCompactDto, Void> body = new ApiResponse<>();
		when(feign.jvmCompact("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.compact("Bearer t").getBody());
		verify(feign).jvmCompact("Bearer t", "203.0.113.5");
	}
}
