package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.ZerodhaSaveRequestDto;
import com.wealth.common.model.dto.admin.ZerodhaSessionRequestDto;
import com.wealth.common.model.dto.admin.ZerodhaStatusDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class ZerodhaControllerTest {

	private WealthFeignClient feign;
	private ZerodhaController controller;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		controller = new ZerodhaController(feign);
		RequestHeaderUtil.setIp("203.0.113.5");
	}

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	private static String code(Runnable call) {
		return assertThrows(KarthiException.class, call::run).getMessage();
	}

	@Test
	void statusFetchAndRemoveAreForwardedWithTheTokenAndTheCallerIp() {
		ApiResponse<ZerodhaStatusDto, Void> body = new ApiResponse<>();
		ApiResponse<Boolean, Void> removed = new ApiResponse<>();
		when(feign.zerodhaStatus("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.zerodhaFetch("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.zerodhaRemove("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(removed));

		assertEquals(body, controller.status("Bearer t").getBody());
		assertEquals(body, controller.fetch("Bearer t").getBody());
		assertEquals(removed, controller.remove("Bearer t").getBody());
	}

	@Test
	void theKeysAndTheSignInTokenAreCheckedAtTheEdgeThenForwarded() {
		ZerodhaSaveRequestDto keys = new ZerodhaSaveRequestDto();
		keys.setApiKey("mykey123");
		keys.setApiSecret("");
		ZerodhaSessionRequestDto token = new ZerodhaSessionRequestDto();
		token.setRequestToken("reqtok789abc");
		ApiResponse<ZerodhaStatusDto, Void> body = new ApiResponse<>();
		when(feign.zerodhaSave("Bearer t", "203.0.113.5", keys)).thenReturn(ResponseEntity.ok(body));
		when(feign.zerodhaSession("Bearer t", "203.0.113.5", token)).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.save("Bearer t", keys).getBody());
		assertEquals(body, controller.session("Bearer t", token).getBody());

		ZerodhaSaveRequestDto longKey = new ZerodhaSaveRequestDto();
		longKey.setApiKey("k".repeat(201));
		assertEquals(BaseError.PROVIDER_INVALID, code(() -> controller.save("Bearer t", longKey)));
		assertEquals(BaseError.PROVIDER_INVALID, code(() -> controller.save("Bearer t", null)));
		ZerodhaSessionRequestDto empty = new ZerodhaSessionRequestDto();
		empty.setRequestToken(" ");
		assertEquals(BaseError.PROVIDER_INVALID, code(() -> controller.session("Bearer t", empty)));
		assertEquals(BaseError.PROVIDER_INVALID, code(() -> controller.session("Bearer t", null)));
		verify(feign, times(1)).zerodhaSave(any(), any(), any());
		verify(feign, times(1)).zerodhaSession(any(), any(), any());
	}
}
