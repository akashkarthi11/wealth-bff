package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.bills.AlertConfirmRequestDto;
import com.wealth.common.model.dto.bills.AlertsDto;
import com.wealth.common.model.dto.bills.SubscriptionRequestDto;
import com.wealth.common.model.dto.bills.SubscriptionStatusRequestDto;
import com.wealth.common.model.dto.bills.SubscriptionsDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class BillsControllerTest {

	private static final String ID = "11111111-1111-1111-1111-111111111111";

	private WealthFeignClient feign;
	private BillsController controller;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		controller = new BillsController(feign);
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
	void theAlertsAndSubscriptionsAreForwardedWithTheTokenAndTheCallerIp() {
		ApiResponse<AlertsDto, Void> alerts = new ApiResponse<>();
		ApiResponse<SubscriptionsDto, Void> subscriptions = new ApiResponse<>();
		when(feign.billsAlerts("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(alerts));
		when(feign.billsSubscriptions("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(subscriptions));

		assertEquals(alerts, controller.alerts("Bearer t").getBody());
		assertEquals(subscriptions, controller.subscriptions("Bearer t").getBody());
	}

	@Test
	void aConfirmWithGoodIdsIsForwardedAndABadOneIsRefusedAtTheEdge() {
		AlertConfirmRequestDto ok = new AlertConfirmRequestDto();
		ok.setAlertId(ID);
		ok.setTransactionId(ID);
		ApiResponse<AlertsDto, Void> body = new ApiResponse<>();
		when(feign.billsConfirm("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.confirm("Bearer t", ok).getBody());

		AlertConfirmRequestDto bad = new AlertConfirmRequestDto();
		bad.setAlertId("x");
		bad.setTransactionId(ID);
		assertEquals(BaseError.INVALID_REQUEST, code(() -> controller.confirm("Bearer t", bad)));
		assertEquals(BaseError.INVALID_REQUEST, code(() -> controller.confirm("Bearer t", null)));
		verify(feign, never()).billsConfirm(any(), any(), org.mockito.ArgumentMatchers.argThat(r -> "x".equals(r.getAlertId())));
	}

	@Test
	void skippingAnAlertIsCheckedAtTheEdgeThenForwarded() {
		com.wealth.common.model.dto.IdRequestDto ok = new com.wealth.common.model.dto.IdRequestDto();
		ok.setId(ID);
		ApiResponse<AlertsDto, Void> body = new ApiResponse<>();
		when(feign.billsSkip("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.skip("Bearer t", ok).getBody());

		com.wealth.common.model.dto.IdRequestDto bad = new com.wealth.common.model.dto.IdRequestDto();
		bad.setId("x");
		assertEquals(BaseError.INVALID_REQUEST, code(() -> controller.skip("Bearer t", bad)));
		assertEquals(BaseError.INVALID_REQUEST, code(() -> controller.skip("Bearer t", null)));
		verify(feign, never()).billsSkip(any(), any(), org.mockito.ArgumentMatchers.argThat(r -> "x".equals(r.getId())));
	}

	@Test
	void aSubscriptionIsCheckedAtTheEdgeThenForwarded() {
		SubscriptionRequestDto ok = new SubscriptionRequestDto();
		ok.setName("Netflix");
		ok.setAmount(new BigDecimal("199"));
		ok.setFrequency("monthly");
		ok.setNextDueOn("2026-12-20");
		ok.setAccountId(ID);
		ApiResponse<SubscriptionsDto, Void> body = new ApiResponse<>();
		when(feign.billsSaveSubscription("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.saveSubscription("Bearer t", ok).getBody());

		SubscriptionRequestDto longName = new SubscriptionRequestDto();
		longName.setName("x".repeat(61));
		assertEquals(BaseError.INVALID_REQUEST, code(() -> controller.saveSubscription("Bearer t", longName)));
		SubscriptionRequestDto badAccount = new SubscriptionRequestDto();
		badAccount.setName("Netflix");
		badAccount.setAccountId("nope");
		assertEquals(BaseError.INVALID_REQUEST, code(() -> controller.saveSubscription("Bearer t", badAccount)));
		assertEquals(BaseError.INVALID_REQUEST, code(() -> controller.saveSubscription("Bearer t", null)));
	}

	@Test
	void aStatusChangeNeedsAnIdAndIsForwarded() {
		SubscriptionStatusRequestDto ok = new SubscriptionStatusRequestDto();
		ok.setId(ID);
		ok.setStatus("paused");
		ApiResponse<SubscriptionsDto, Void> body = new ApiResponse<>();
		when(feign.billsSubscriptionStatus("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.setSubscriptionStatus("Bearer t", ok).getBody());

		SubscriptionStatusRequestDto bad = new SubscriptionStatusRequestDto();
		bad.setId("x");
		assertEquals(BaseError.INVALID_REQUEST, code(() -> controller.setSubscriptionStatus("Bearer t", bad)));
	}

	@Test
	void aSubscriptionLinkNeedsBothIdsAndIsForwarded() {
		com.wealth.common.model.dto.bills.SubscriptionLinkRequestDto ok = new com.wealth.common.model.dto.bills.SubscriptionLinkRequestDto();
		ok.setId(ID);
		ok.setTransactionId(ID);
		ApiResponse<SubscriptionsDto, Void> body = new ApiResponse<>();
		when(feign.billsSubscriptionLink("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.linkSubscriptionPayment("Bearer t", ok).getBody());

		com.wealth.common.model.dto.bills.SubscriptionLinkRequestDto bad = new com.wealth.common.model.dto.bills.SubscriptionLinkRequestDto();
		bad.setId(ID);
		bad.setTransactionId("x");
		assertEquals(BaseError.INVALID_REQUEST, code(() -> controller.linkSubscriptionPayment("Bearer t", bad)));
		assertEquals(BaseError.INVALID_REQUEST, code(() -> controller.subscriptionPayments("Bearer t", null)));
	}

	@Test
	void skippingASubscriptionIsCheckedAtTheEdgeThenForwarded() {
		com.wealth.common.model.dto.IdRequestDto ok = new com.wealth.common.model.dto.IdRequestDto();
		ok.setId(ID);
		ApiResponse<SubscriptionsDto, Void> body = new ApiResponse<>();
		when(feign.billsSubscriptionSkip("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.skipSubscription("Bearer t", ok).getBody());

		com.wealth.common.model.dto.IdRequestDto bad = new com.wealth.common.model.dto.IdRequestDto();
		bad.setId("x");
		assertEquals(BaseError.INVALID_REQUEST, code(() -> controller.skipSubscription("Bearer t", bad)));
	}
}
