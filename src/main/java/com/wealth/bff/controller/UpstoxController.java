package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfUpstoxContract;
import com.wealth.bff.validator.UpstoxValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.admin.UpstoxSaveRequestDto;
import com.wealth.common.model.dto.admin.UpstoxSessionRequestDto;
import com.wealth.common.model.dto.admin.UpstoxStatusDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class UpstoxController extends WealthBaseController implements IfUpstoxContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(UpstoxController.class);

	private final WealthFeignClient feignClient;

	public UpstoxController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<UpstoxStatusDto, Void>> status(String authorization) throws KarthiException {
		LOGGER.info("Entering upstox status BFF");
		return handleResponse(feignClient.upstoxStatus(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<UpstoxStatusDto, Void>> save(String authorization, UpstoxSaveRequestDto request) throws KarthiException {
		LOGGER.info("Entering upstox save BFF");
		UpstoxValidator.validateSave(request);
		return handleResponse(feignClient.upstoxSave(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<UpstoxStatusDto, Void>> session(String authorization, UpstoxSessionRequestDto request) throws KarthiException {
		LOGGER.info("Entering upstox session BFF");
		UpstoxValidator.validateSession(request);
		return handleResponse(feignClient.upstoxSession(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<UpstoxStatusDto, Void>> fetch(String authorization) throws KarthiException {
		LOGGER.info("Entering upstox fetch BFF");
		return handleResponse(feignClient.upstoxFetch(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<Boolean, Void>> remove(String authorization) throws KarthiException {
		LOGGER.info("Entering upstox remove BFF");
		return handleResponse(feignClient.upstoxRemove(authorization, RequestHeaderUtil.getIp()));
	}
}
