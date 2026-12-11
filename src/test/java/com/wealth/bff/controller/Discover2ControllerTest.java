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
import com.wealth.common.model.dto.discover2.Discover2ListDto;
import com.wealth.common.model.dto.discover2.Discover2SettingsDto;
import com.wealth.common.model.dto.discover2.Discover2SettingsRequestDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class Discover2ControllerTest {

	private WealthFeignClient feign;
	private Discover2Controller controller;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		controller = new Discover2Controller(feign);
		RequestHeaderUtil.setIp("203.0.113.5");
	}

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	@Test
	void listIsForwardedOnceWithTheTokenAndTheCallerIp() {
		ApiResponse<Discover2ListDto, Void> body = new ApiResponse<>();
		when(feign.discover2List("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.list("Bearer t").getBody());
		verify(feign).discover2List("Bearer t", "203.0.113.5");
	}

	@Test
	void theSettingsRoutesAreForwardedWithTheTokenAndTheCallerIp() {
		ApiResponse<Discover2SettingsDto, Void> body = new ApiResponse<>();
		Discover2SettingsRequestDto request = new Discover2SettingsRequestDto();
		request.setShortlistSize(40);
		when(feign.discover2SettingsGet("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.discover2SettingsUpdate("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(body));
		when(feign.discover2SettingsReset("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.settingsGet("Bearer t").getBody());
		assertEquals(body, controller.settingsUpdate("Bearer t", request).getBody());
		assertEquals(body, controller.settingsReset("Bearer t").getBody());
		verify(feign).discover2SettingsUpdate("Bearer t", "203.0.113.5", request);
	}
}
