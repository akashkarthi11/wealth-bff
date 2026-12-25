package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfBrokerContract;
import com.wealth.bff.validator.BrokerValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.admin.BrokerFetchAllDto;
import com.wealth.common.model.dto.admin.BrokerHistoryRequestDto;
import com.wealth.common.model.dto.admin.BrokerHistoryResultDto;
import com.wealth.common.model.dto.admin.BrokerUserSaveRequestDto;
import com.wealth.common.model.dto.admin.BrokerUserStatusDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class BrokerController extends WealthBaseController implements IfBrokerContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(BrokerController.class);

	private final WealthFeignClient feignClient;

	public BrokerController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<BrokerUserStatusDto, Void>> status(String authorization) throws KarthiException {
		LOGGER.info("Entering broker status BFF");
		return handleResponse(feignClient.brokerStatus(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<BrokerUserStatusDto, Void>> save(String authorization, BrokerUserSaveRequestDto request) throws KarthiException {
		LOGGER.info("Entering broker save BFF");
		BrokerValidator.validateSave(request);
		return handleResponse(feignClient.brokerSave(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<BrokerUserStatusDto, Void>> test(String authorization) throws KarthiException {
		LOGGER.info("Entering broker test BFF");
		return handleResponse(feignClient.brokerTest(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<BrokerUserStatusDto, Void>> fetch(String authorization) throws KarthiException {
		LOGGER.info("Entering broker fetch BFF");
		return handleResponse(feignClient.brokerFetch(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<BrokerFetchAllDto, Void>> fetchAll(String authorization) throws KarthiException {
		LOGGER.info("Entering broker fetch all BFF");
		return handleResponse(feignClient.brokerFetchAll(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<BrokerHistoryResultDto, Void>> historyStatus(String authorization) throws KarthiException {
		LOGGER.info("Entering broker history status BFF");
		return handleResponse(feignClient.brokerHistoryStatus(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<BrokerHistoryResultDto, Void>> history(String authorization, BrokerHistoryRequestDto request) throws KarthiException {
		LOGGER.info("Entering broker history BFF");
		BrokerValidator.validateHistory(request);
		return handleResponse(feignClient.brokerHistory(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<BrokerUserSaveRequestDto, Void>> values(String authorization) throws KarthiException {
		LOGGER.info("Entering broker values BFF");
		return handleResponse(feignClient.brokerValues(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<Boolean, Void>> remove(String authorization) throws KarthiException {
		LOGGER.info("Entering broker remove BFF");
		return handleResponse(feignClient.brokerRemove(authorization, RequestHeaderUtil.getIp()));
	}
}
