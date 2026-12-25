package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.BrokerHistoryResultDto;
import com.wealth.common.model.dto.admin.BrokerUserSaveRequestDto;
import com.wealth.common.model.dto.admin.BrokerUserStatusDto;

class BrokerControllerTest {

	private WealthFeignClient feign;
	private BrokerController controller;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		controller = new BrokerController(feign);
	}

	@Test
	void everyCallIsForwardedWithTheTokenAndALoginIsCheckedAtTheEdge() {
		ApiResponse<BrokerUserStatusDto, Void> status = new ApiResponse<>();
		when(feign.brokerStatus(any(), any())).thenReturn(ResponseEntity.ok(status));
		when(feign.brokerSave(any(), any(), any())).thenReturn(ResponseEntity.ok(status));
		when(feign.brokerTest(any(), any())).thenReturn(ResponseEntity.ok(status));
		when(feign.brokerFetch(any(), any())).thenReturn(ResponseEntity.ok(status));
		when(feign.brokerRemove(any(), any())).thenReturn(ResponseEntity.ok(new ApiResponse<>()));

		assertEquals(status, controller.status("Bearer t").getBody());
		assertEquals(status, controller.test("Bearer t").getBody());
		assertEquals(status, controller.fetch("Bearer t").getBody());
		ApiResponse<BrokerHistoryResultDto, Void> history = new ApiResponse<>();
		when(feign.brokerHistory(any(), any(), any())).thenReturn(ResponseEntity.ok(history));
		assertEquals(history, controller.history("Bearer t", null).getBody());
		com.wealth.common.model.dto.admin.BrokerHistoryRequestDto from = new com.wealth.common.model.dto.admin.BrokerHistoryRequestDto();
		from.setFromDate("2026-01-01");
		assertEquals(history, controller.history("Bearer t", from).getBody());
		verify(feign).brokerHistory(eq("Bearer t"), any(), eq(from));
		from.setFromDate("01/01/2026");
		org.junit.jupiter.api.Assertions.assertEquals(com.wealth.common.generic.BaseError.HISTORY_FROM_INVALID, org.junit.jupiter.api.Assertions.assertThrows(com.wealth.common.generic.KarthiException.class, () -> controller.history("Bearer t", from)).getMessage());
		verify(feign).brokerHistory(eq("Bearer t"), any(), eq(null));
		when(feign.brokerHistoryStatus(any(), any())).thenReturn(ResponseEntity.ok(history));
		assertEquals(history, controller.historyStatus("Bearer t").getBody());
		verify(feign).brokerHistoryStatus(eq("Bearer t"), any());
		ApiResponse<com.wealth.common.model.dto.admin.BrokerFetchAllDto, Void> all = new ApiResponse<>();
		when(feign.brokerFetchAll(any(), any())).thenReturn(ResponseEntity.ok(all));
		assertEquals(all, controller.fetchAll("Bearer t").getBody());
		verify(feign).brokerFetchAll(eq("Bearer t"), any());
		controller.remove("Bearer t");

		BrokerUserSaveRequestDto login = new BrokerUserSaveRequestDto();
		login.setApiKey("key");
		login.setPin("1234");
		assertEquals(status, controller.save("Bearer t", login).getBody());

		login.setApiKey("x".repeat(201));
		assertThrows(KarthiException.class, () -> controller.save("Bearer t", login));
		login.setApiKey("a\nb");
		assertThrows(KarthiException.class, () -> controller.save("Bearer t", login));
		assertThrows(KarthiException.class, () -> controller.save("Bearer t", null));
		verify(feign, org.mockito.Mockito.times(1)).brokerSave(any(), any(), any());
		verify(feign, never()).brokerSave(any(), any(), org.mockito.ArgumentMatchers.isNull());
	}
}
