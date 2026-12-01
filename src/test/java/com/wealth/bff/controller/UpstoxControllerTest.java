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
import com.wealth.common.model.dto.admin.UpstoxSaveRequestDto;
import com.wealth.common.model.dto.admin.UpstoxSessionRequestDto;
import com.wealth.common.model.dto.admin.UpstoxStatusDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class UpstoxControllerTest {

	private WealthFeignClient feign;
	private UpstoxController controller;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		controller = new UpstoxController(feign);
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
		ApiResponse<UpstoxStatusDto, Void> body = new ApiResponse<>();
		ApiResponse<Boolean, Void> removed = new ApiResponse<>();
		when(feign.upstoxStatus("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.upstoxFetch("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.upstoxRemove("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(removed));

		assertEquals(body, controller.status("Bearer t").getBody());
		assertEquals(body, controller.fetch("Bearer t").getBody());
		assertEquals(removed, controller.remove("Bearer t").getBody());
	}

	@Test
	void theKeysAndTheSignInTokenAreCheckedAtTheEdgeThenForwarded() {
		UpstoxSaveRequestDto keys = new UpstoxSaveRequestDto();
		keys.setApiKey("mykey123");
		keys.setApiSecret("");
		UpstoxSessionRequestDto token = new UpstoxSessionRequestDto();
		token.setCode("reqtok789abc");
		ApiResponse<UpstoxStatusDto, Void> body = new ApiResponse<>();
		when(feign.upstoxSave("Bearer t", "203.0.113.5", keys)).thenReturn(ResponseEntity.ok(body));
		when(feign.upstoxSession("Bearer t", "203.0.113.5", token)).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.save("Bearer t", keys).getBody());
		assertEquals(body, controller.session("Bearer t", token).getBody());

		UpstoxSaveRequestDto longKey = new UpstoxSaveRequestDto();
		longKey.setApiKey("k".repeat(201));
		assertEquals(BaseError.PROVIDER_INVALID, code(() -> controller.save("Bearer t", longKey)));
		UpstoxSaveRequestDto longUri = new UpstoxSaveRequestDto();
		longUri.setRedirectUri("https://" + "a".repeat(300));
		assertEquals(BaseError.PROVIDER_INVALID, code(() -> controller.save("Bearer t", longUri)));
		assertEquals(BaseError.PROVIDER_INVALID, code(() -> controller.save("Bearer t", null)));
		UpstoxSessionRequestDto empty = new UpstoxSessionRequestDto();
		empty.setCode(" ");
		assertEquals(BaseError.PROVIDER_INVALID, code(() -> controller.session("Bearer t", empty)));
		assertEquals(BaseError.PROVIDER_INVALID, code(() -> controller.session("Bearer t", null)));
		verify(feign, times(1)).upstoxSave(any(), any(), any());
		verify(feign, times(1)).upstoxSession(any(), any(), any());
	}
}
