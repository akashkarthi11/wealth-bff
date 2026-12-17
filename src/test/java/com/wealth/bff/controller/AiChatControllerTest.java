package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class AiChatControllerTest {

	private WealthFeignClient feign;
	private AiChatController controller;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		controller = new AiChatController(feign, mock(com.wealth.bff.client.BssEndpoint.class));
		RequestHeaderUtil.setIp("203.0.113.5");
	}

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	@Test
	void theQuestionIsForwardedWithTheTokenAndTheCallerIp() {
		ApiResponse<String, Void> body = new ApiResponse<>();
		when(feign.aiChatAsk("Bearer t", "203.0.113.5", "What is a mutual fund?")).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, controller.ask("Bearer t", "What is a mutual fund?").getBody());
	}

	@Test
	void aStreamedQuestionIsCheckedAtTheEdgeToo() {
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> controller.stream("Bearer t", " ")).getMessage());
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> controller.stream("Bearer t", null)).getMessage());
	}

	@Test
	void anEmptyOrTooLongQuestionNeverReachesTheBss() {
		String tooLong = "x".repeat(WealthConstants.AI_CHAT_PROMPT_MAX + 1);

		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> controller.ask("Bearer t", " ")).getMessage());
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> controller.ask("Bearer t", null)).getMessage());
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> controller.ask("Bearer t", tooLong)).getMessage());
		verify(feign, never()).aiChatAsk(anyString(), any(), anyString());
	}
}
