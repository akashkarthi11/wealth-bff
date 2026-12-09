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
import com.wealth.common.model.dto.life.LifeViewDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class LifeControllerTest {

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	@Test
	void viewAndPlanAreForwardedWithTheTokenAndTheCallerIp() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<LifeViewDto, Void> view = new ApiResponse<>();
		ApiResponse<LifeViewDto, Void> plan = new ApiResponse<>();
		when(feign.lifeView("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(view));
		when(feign.lifePlan("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(plan));
		LifeController controller = new LifeController(feign);

		assertEquals(view, controller.view("Bearer t").getBody());
		assertEquals(plan, controller.plan("Bearer t").getBody());
		verify(feign).lifePlan("Bearer t", "203.0.113.5");
	}
}
