package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.bills.AlertConfirmRequestDto;
import com.wealth.common.model.dto.bills.AlertsDto;
import com.wealth.common.model.dto.bills.SubscriptionLinkRequestDto;
import com.wealth.common.model.dto.bills.SubscriptionPaymentsDto;
import com.wealth.common.model.dto.bills.SubscriptionRequestDto;
import com.wealth.common.model.dto.bills.SubscriptionStatusRequestDto;
import com.wealth.common.model.dto.bills.SubscriptionsDto;

// The Alerts and Subscriptions screens: each signed-in user sees and changes their own; the BSS checks every id is theirs.
@RequestMapping(WealthConstants.BILLS_BASE)
public interface IfBillsContract {

	@PostMapping(WealthConstants.BILLS_ALERTS)
	ResponseEntity<ApiResponse<AlertsDto, Void>> alerts(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.BILLS_ALERT_CONFIRM)
	ResponseEntity<ApiResponse<AlertsDto, Void>> confirm(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody AlertConfirmRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.BILLS_ALERT_SKIP)
	ResponseEntity<ApiResponse<AlertsDto, Void>> skip(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody IdRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.BILLS_SUBSCRIPTIONS)
	ResponseEntity<ApiResponse<SubscriptionsDto, Void>> subscriptions(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.BILLS_SUBSCRIPTION_SAVE)
	ResponseEntity<ApiResponse<SubscriptionsDto, Void>> saveSubscription(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody SubscriptionRequestDto request)
			throws KarthiException;

	@PostMapping(WealthConstants.BILLS_SUBSCRIPTION_STATUS)
	ResponseEntity<ApiResponse<SubscriptionsDto, Void>> setSubscriptionStatus(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody SubscriptionStatusRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.BILLS_SUBSCRIPTION_PAYMENTS)
	ResponseEntity<ApiResponse<SubscriptionPaymentsDto, Void>> subscriptionPayments(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody IdRequestDto request)
			throws KarthiException;

	@PostMapping(WealthConstants.BILLS_SUBSCRIPTION_LINK)
	ResponseEntity<ApiResponse<SubscriptionsDto, Void>> linkSubscriptionPayment(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody SubscriptionLinkRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.BILLS_SUBSCRIPTION_SKIP)
	ResponseEntity<ApiResponse<SubscriptionsDto, Void>> skipSubscription(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody IdRequestDto request)
			throws KarthiException;
}
