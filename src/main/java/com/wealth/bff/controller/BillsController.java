package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfBillsContract;
import com.wealth.bff.validator.BillsValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.bills.AlertConfirmRequestDto;
import com.wealth.common.model.dto.bills.AlertsDto;
import com.wealth.common.model.dto.bills.SubscriptionLinkRequestDto;
import com.wealth.common.model.dto.bills.SubscriptionPaymentsDto;
import com.wealth.common.model.dto.bills.SubscriptionRequestDto;
import com.wealth.common.model.dto.bills.SubscriptionStatusRequestDto;
import com.wealth.common.model.dto.bills.SubscriptionsDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class BillsController extends WealthBaseController implements IfBillsContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(BillsController.class);

	private final WealthFeignClient feignClient;

	public BillsController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<AlertsDto, Void>> alerts(String authorization) throws KarthiException {
		LOGGER.info("Entering alerts BFF");
		return handleResponse(feignClient.billsAlerts(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<AlertsDto, Void>> confirm(String authorization, AlertConfirmRequestDto request) throws KarthiException {
		LOGGER.info("Entering confirm BFF");
		BillsValidator.validateConfirm(request);
		return handleResponse(feignClient.billsConfirm(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<AlertsDto, Void>> skip(String authorization, IdRequestDto request) throws KarthiException {
		LOGGER.info("Entering skip BFF");
		BillsValidator.validateSkip(request);
		return handleResponse(feignClient.billsSkip(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<SubscriptionsDto, Void>> subscriptions(String authorization) throws KarthiException {
		LOGGER.info("Entering subscriptions BFF");
		return handleResponse(feignClient.billsSubscriptions(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<SubscriptionsDto, Void>> saveSubscription(String authorization, SubscriptionRequestDto request) throws KarthiException {
		LOGGER.info("Entering saveSubscription BFF");
		BillsValidator.validateSubscription(request);
		return handleResponse(feignClient.billsSaveSubscription(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<SubscriptionsDto, Void>> setSubscriptionStatus(String authorization, SubscriptionStatusRequestDto request) throws KarthiException {
		LOGGER.info("Entering setSubscriptionStatus BFF");
		BillsValidator.validateStatus(request);
		return handleResponse(feignClient.billsSubscriptionStatus(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<SubscriptionPaymentsDto, Void>> subscriptionPayments(String authorization, IdRequestDto request) throws KarthiException {
		LOGGER.info("Entering subscriptionPayments BFF");
		BillsValidator.validateSkip(request);
		return handleResponse(feignClient.billsSubscriptionPayments(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<SubscriptionsDto, Void>> linkSubscriptionPayment(String authorization, SubscriptionLinkRequestDto request) throws KarthiException {
		LOGGER.info("Entering linkSubscriptionPayment BFF");
		BillsValidator.validateLink(request);
		return handleResponse(feignClient.billsSubscriptionLink(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<SubscriptionsDto, Void>> skipSubscription(String authorization, IdRequestDto request) throws KarthiException {
		LOGGER.info("Entering skipSubscription BFF");
		BillsValidator.validateSkip(request);
		return handleResponse(feignClient.billsSubscriptionSkip(authorization, RequestHeaderUtil.getIp(), request));
	}
}
