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
import com.wealth.common.model.dto.invest.OrderBlockBoardDto;
import com.wealth.common.model.dto.invest.OrderBlockRequestDto;
import com.wealth.common.model.dto.invest.OrderBlockResultDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class OrderBlockControllerTest {

	private WealthFeignClient feign;
	private OrderBlockController controller;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		controller = new OrderBlockController(feign);
		RequestHeaderUtil.setIp("203.0.113.5");
	}

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	@Test
	void scanIsForwardedOnceWithTheTokenTheCallerIpAndTheRequest() {
		OrderBlockRequestDto request = new OrderBlockRequestDto();
		request.setSymbol("RELIANCE");
		ApiResponse<OrderBlockResultDto, Void> body = new ApiResponse<>();
		when(feign.orderBlockScan("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.scan("Bearer t", request).getBody());
		verify(feign).orderBlockScan("Bearer t", "203.0.113.5", request);
	}

	@Test
	void boardIsForwardedWithTheTokenAndTheCallerIp() {
		ApiResponse<OrderBlockBoardDto, Void> body = new ApiResponse<>();
		when(feign.orderBlockBoard("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.board("Bearer t").getBody());
	}
}
