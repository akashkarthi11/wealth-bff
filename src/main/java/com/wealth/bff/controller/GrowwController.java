package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfGrowwContract;
import com.wealth.bff.validator.GrowwValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.admin.GrowwSaveRequestDto;
import com.wealth.common.model.dto.admin.GrowwStatusDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class GrowwController extends WealthBaseController implements IfGrowwContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(GrowwController.class);

	private final WealthFeignClient feignClient;

	public GrowwController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<GrowwStatusDto, Void>> status(String authorization) throws KarthiException {
		LOGGER.info("Entering groww status BFF");
		return handleResponse(feignClient.growwStatus(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<GrowwStatusDto, Void>> save(String authorization, GrowwSaveRequestDto request) throws KarthiException {
		LOGGER.info("Entering groww save BFF");
		GrowwValidator.validateSave(request);
		return handleResponse(feignClient.growwSave(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<GrowwStatusDto, Void>> test(String authorization) throws KarthiException {
		LOGGER.info("Entering groww test BFF");
		return handleResponse(feignClient.growwTest(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<Boolean, Void>> remove(String authorization) throws KarthiException {
		LOGGER.info("Entering groww remove BFF");
		return handleResponse(feignClient.growwRemove(authorization, RequestHeaderUtil.getIp()));
	}
}
