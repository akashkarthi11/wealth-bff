package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfPasskeyContract;
import com.wealth.bff.validator.PasskeyValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.customer.LoginResponseDto;
import com.wealth.common.model.dto.passkey.PasskeyFinishRequestDto;
import com.wealth.common.model.dto.passkey.PasskeyListDto;
import com.wealth.common.model.dto.passkey.PasskeyStartDto;
import com.wealth.common.model.dto.passkey.PasskeyStartRequestDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class PasskeyController extends WealthBaseController implements IfPasskeyContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(PasskeyController.class);

	private final WealthFeignClient feignClient;

	public PasskeyController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<PasskeyStartDto, Void>> loginStart(PasskeyStartRequestDto request) throws KarthiException {
		LOGGER.info("Entering passkey loginStart BFF");
		PasskeyValidator.validateStart(request);
		return handleResponse(feignClient.passkeyLoginStart(RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<LoginResponseDto, Void>> loginFinish(PasskeyFinishRequestDto request) throws KarthiException {
		LOGGER.info("Entering passkey loginFinish BFF");
		PasskeyValidator.validateFinish(request);
		return handleResponse(feignClient.passkeyLoginFinish(RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<PasskeyStartDto, Void>> registerStart(String authorization, PasskeyStartRequestDto request) throws KarthiException {
		LOGGER.info("Entering passkey registerStart BFF");
		PasskeyValidator.validateStart(request);
		return handleResponse(feignClient.passkeyRegisterStart(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<PasskeyListDto, Void>> registerFinish(String authorization, PasskeyFinishRequestDto request) throws KarthiException {
		LOGGER.info("Entering passkey registerFinish BFF");
		PasskeyValidator.validateFinish(request);
		return handleResponse(feignClient.passkeyRegisterFinish(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<PasskeyListDto, Void>> list(String authorization) throws KarthiException {
		LOGGER.info("Entering passkey list BFF");
		return handleResponse(feignClient.passkeyList(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<PasskeyListDto, Void>> remove(String authorization, IdRequestDto request) throws KarthiException {
		LOGGER.info("Entering passkey remove BFF");
		PasskeyValidator.validateId(request);
		return handleResponse(feignClient.passkeyRemove(authorization, RequestHeaderUtil.getIp(), request));
	}
}
