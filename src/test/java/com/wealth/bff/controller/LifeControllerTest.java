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
import com.wealth.common.model.dto.life.LifePlannerAnswersDto;
import com.wealth.common.model.dto.life.LifePlannerDto;
import com.wealth.common.model.dto.life.LifePlannerResultDto;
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

	@Test
	void plannerCallsAreForwardedWithTheTokenTheIpAndTheAnswers() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		LifePlannerAnswersDto answers = new LifePlannerAnswersDto();
		ApiResponse<LifePlannerDto, Void> start = new ApiResponse<>();
		ApiResponse<LifePlannerResultDto, Void> calc = new ApiResponse<>();
		ApiResponse<LifePlannerResultDto, Void> save = new ApiResponse<>();
		ApiResponse<LifePlannerDto, Void> gone = new ApiResponse<>();
		when(feign.lifePlannerView("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(start));
		when(feign.lifePlannerCalc("Bearer t", "203.0.113.5", answers)).thenReturn(ResponseEntity.ok(calc));
		when(feign.lifePlannerSave("Bearer t", "203.0.113.5", answers)).thenReturn(ResponseEntity.ok(save));
		when(feign.lifePlannerDelete("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(gone));
		LifeController controller = new LifeController(feign);

		assertEquals(start, controller.plannerView("Bearer t").getBody());
		assertEquals(calc, controller.plannerCalc("Bearer t", answers).getBody());
		assertEquals(save, controller.plannerSave("Bearer t", answers).getBody());
		assertEquals(gone, controller.plannerDelete("Bearer t").getBody());
	}
}
