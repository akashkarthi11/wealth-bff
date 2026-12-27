package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.ApiResponseTemplate;
import com.wealth.common.generic.BaseError;
import com.wealth.common.model.dto.videoideas.AiCallRequestDto;
import com.wealth.common.model.dto.videoideas.AiCallResultDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class AiKeyControllerTest {

	// A made-up key of the right shape: wk_ and 43 letters.
	private static final String KEY = "wk_" + "a".repeat(43);
	private static final String ID = "11111111-1111-1111-1111-111111111111";

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	private static AiCallRequestDto call(String key, String call) {
		AiCallRequestDto request = new AiCallRequestDto();
		request.setKey(key);
		request.setCall(call);
		return request;
	}

	private static AiCallResultDto refusal(AiKeyController controller, AiCallRequestDto request) {
		ResponseEntity<ApiResponse<AiCallResultDto, Void>> answer = controller.call(request);
		assertEquals(200, answer.getStatusCode().value());
		assertEquals(BaseError.Success, answer.getBody().getErrorCode());
		AiCallResultDto result = answer.getBody().getData();
		assertFalse(result.isOk());
		return result;
	}

	@Test
	void aWellShapedCallGoesOnWithTheCallersAddressNeverTheOneInTheBody() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<AiCallResultDto, Void> body = new ApiResponse<>();
		AiCallRequestDto request = call(KEY, "ideas");
		request.setIp("10.0.0.1");
		request.setChannelId(ID);
		request.setIdeaId(ID);
		request.setKind("viewer_test");
		request.setText("x".repeat(60000));
		request.setData(Map.of("title", "What is a SIP?"));
		when(feign.aiKeyCall("203.0.113.5", request)).thenReturn(ResponseEntity.ok(body));

		AiKeyController controller = new AiKeyController(feign, new ApiResponseTemplate());
		assertSame(body, controller.call(request).getBody());
		assertEquals("203.0.113.5", request.getIp());
		assertEquals(KEY, request.getKey());
		assertEquals("What is a SIP?", request.getData().get("title"));
	}

	@Test
	void anAddressSentInTheBodyIsDroppedWhenTheServerSawNone() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		ApiResponse<AiCallResultDto, Void> body = new ApiResponse<>();
		AiCallRequestDto request = call(KEY, "start");
		request.setIp("10.0.0.1");
		when(feign.aiKeyCall(null, request)).thenReturn(ResponseEntity.ok(body));

		AiKeyController controller = new AiKeyController(feign, new ApiResponseTemplate());
		assertSame(body, controller.call(request).getBody());
		assertNull(request.getIp());
	}

	@Test
	void theStatusTheBssAnswersWithIsKept() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		ApiResponse<AiCallResultDto, Void> body = new ApiResponse<>();
		AiCallRequestDto request = call(KEY, "after-public");
		when(feign.aiKeyCall(null, request)).thenReturn(ResponseEntity.status(429).body(body));

		ResponseEntity<ApiResponse<AiCallResultDto, Void>> answer = new AiKeyController(feign, new ApiResponseTemplate()).call(request);
		assertEquals(429, answer.getStatusCode().value());
		assertSame(body, answer.getBody());
	}

	@Test
	void aCallWithoutAKeyIsAnsweredAsKeyInvalidAndNeverReachesTheBss() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		AiKeyController controller = new AiKeyController(feign, new ApiResponseTemplate());
		for (AiCallRequestDto bad : java.util.Arrays.asList(null, call(null, "ideas"), call("  ", "ideas"), call("k".repeat(61), "ideas"))) {
			AiCallResultDto result = refusal(controller, bad);
			assertEquals("key_invalid", result.getCode());
			assertEquals(AiKeyController.NOTE_NO_KEY, result.getNote());
			assertNull(result.getCall());
			assertTrue(result.getData().isEmpty());
		}
		verifyNoInteractions(feign);
	}

	@Test
	void aCallWithoutAKnownShapeOfNameIsAnsweredAsUnknownCall() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		AiKeyController controller = new AiKeyController(feign, new ApiResponseTemplate());
		for (String name : java.util.Arrays.asList(null, "", "Ideas", "ideas/../x", "ideas 1", "start_upload", "a".repeat(41))) {
			AiCallResultDto result = refusal(controller, call(KEY, name));
			assertEquals("unknown_call", result.getCode());
			assertEquals(AiKeyController.NOTE_UNKNOWN_CALL, result.getNote());
			assertNull(result.getCall());
		}
		verifyNoInteractions(feign);
	}

	@Test
	void somethingTooLongIsRefusedAndOnTheLimitGoesOn() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		AiKeyController controller = new AiKeyController(feign, new ApiResponseTemplate());
		AiCallRequestDto channel = call(KEY, "ideas");
		channel.setChannelId("x".repeat(41));
		AiCallRequestDto idea = call(KEY, "claim");
		idea.setIdeaId("x".repeat(41));
		AiCallRequestDto kind = call(KEY, "guides");
		kind.setKind("x".repeat(41));
		AiCallRequestDto text = call(KEY, "lesson-add");
		text.setText("x".repeat(60001));
		for (AiCallRequestDto bad : java.util.List.of(channel, idea, kind, text)) {
			AiCallResultDto result = refusal(controller, bad);
			assertEquals("refused", result.getCode());
			assertEquals(AiKeyController.NOTE_TOO_LONG, result.getNote());
			assertEquals(bad.getCall(), result.getCall());
		}
		verifyNoInteractions(feign);

		AiCallRequestDto onTheLimit = call("k".repeat(60), "a".repeat(40));
		onTheLimit.setChannelId("x".repeat(40));
		onTheLimit.setIdeaId("x".repeat(40));
		onTheLimit.setKind("x".repeat(40));
		ApiResponse<AiCallResultDto, Void> body = new ApiResponse<>();
		when(feign.aiKeyCall(null, onTheLimit)).thenReturn(ResponseEntity.ok(body));
		assertSame(body, controller.call(onTheLimit).getBody());
		verify(feign).aiKeyCall(null, onTheLimit);
	}

	@Test
	void aRefusalNeverCarriesTheKey() throws Exception {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		AiKeyController controller = new AiKeyController(feign, new ApiResponseTemplate());
		AiCallRequestDto tooLong = call(KEY, "lesson-add");
		tooLong.setText("x".repeat(60001));
		ObjectMapper mapper = new ObjectMapper();
		for (AiCallRequestDto bad : java.util.List.of(call(KEY, "Not A Call"), tooLong, call(KEY + "k".repeat(20), "ideas"))) {
			String sent = mapper.writeValueAsString(controller.call(bad).getBody());
			assertFalse(sent.contains(KEY));
		}
	}
}
