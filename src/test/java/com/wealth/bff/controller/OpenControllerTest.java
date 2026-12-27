package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.model.dto.open.OpenBankRateDto;
import com.wealth.common.model.dto.open.OpenMenuDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class OpenControllerTest {

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	@Test
	void bothPublicCallsPassOnOnlyTheCallersAddress() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<List<OpenMenuDto>, Void> menu = new ApiResponse<>();
		ApiResponse<List<OpenBankRateDto>, Void> rates = new ApiResponse<>();
		when(feign.openMenu("203.0.113.5")).thenReturn(ResponseEntity.ok(menu));
		when(feign.openBankRates("203.0.113.5")).thenReturn(ResponseEntity.ok(rates));

		assertEquals(menu, new OpenController(feign).menu().getBody());
		assertEquals(rates, new OpenController(feign).bankRates().getBody());
	}
}
