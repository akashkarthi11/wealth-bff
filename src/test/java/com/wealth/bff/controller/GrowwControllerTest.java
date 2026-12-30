package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.GrowwSaveRequestDto;
import com.wealth.common.model.dto.admin.GrowwStatusDto;

class GrowwControllerTest {

	private WealthFeignClient feign;
	private GrowwController controller;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		controller = new GrowwController(feign);
	}

	private GrowwSaveRequestDto token(String value) {
		GrowwSaveRequestDto request = new GrowwSaveRequestDto();
		request.setToken(value);
		return request;
	}

	@Test
	void everyCallIsForwardedAndTheValuesAreCheckedAtTheEdge() {
		ApiResponse<GrowwStatusDto, Void> status = new ApiResponse<>();
		when(feign.growwStatus(any(), any())).thenReturn(ResponseEntity.ok(status));
		when(feign.growwSave(any(), any(), any())).thenReturn(ResponseEntity.ok(status));
		when(feign.growwTest(any(), any())).thenReturn(ResponseEntity.ok(status));
		when(feign.growwRemove(any(), any())).thenReturn(ResponseEntity.ok(new ApiResponse<>()));

		assertEquals(status, controller.status("Bearer t").getBody());
		assertEquals(status, controller.test("Bearer t").getBody());
		controller.remove("Bearer t");
		assertEquals(status, controller.save("Bearer t", token("abc.def-123")).getBody());

		for (String bad : new String[] { null, "", "   ", "x".repeat(2001), "a\nb" }) {
			assertEquals(BaseError.PROVIDER_INVALID, assertThrows(KarthiException.class, () -> controller.save("Bearer t", token(bad))).getMessage());
		}
		assertThrows(KarthiException.class, () -> controller.save("Bearer t", null));
		GrowwSaveRequestDto details = new GrowwSaveRequestDto();
		details.setApiKey("api-key-1234");
		details.setTotpSecret("JBSWY3DPEHPK3PXP");
		assertEquals(status, controller.save("Bearer t", details).getBody());
		details.setApiKey("1".repeat(2001));
		assertThrows(KarthiException.class, () -> controller.save("Bearer t", details));
		verify(feign, times(2)).growwSave(any(), any(), any());
	}
}
