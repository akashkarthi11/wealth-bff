package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfDiscover2Contract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.discover2.Discover2ListDto;
import com.wealth.common.model.dto.discover2.Discover2SettingsDto;
import com.wealth.common.model.dto.discover2.Discover2SettingsRequestDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class Discover2Controller extends WealthBaseController implements IfDiscover2Contract {

	private static final KarthiLogger LOGGER = new KarthiLogger(Discover2Controller.class);

	private final WealthFeignClient feignClient;

	public Discover2Controller(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<Discover2ListDto, Void>> list(String authorization) throws KarthiException {
		LOGGER.info("Entering discover2 list BFF");
		return handleResponse(feignClient.discover2List(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<Discover2SettingsDto, Void>> settingsGet(String authorization) throws KarthiException {
		LOGGER.info("Entering discover2 settings get BFF");
		return handleResponse(feignClient.discover2SettingsGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<Discover2SettingsDto, Void>> settingsUpdate(String authorization, Discover2SettingsRequestDto request) throws KarthiException {
		LOGGER.info("Entering discover2 settings update BFF");
		return handleResponse(feignClient.discover2SettingsUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<Discover2SettingsDto, Void>> settingsReset(String authorization) throws KarthiException {
		LOGGER.info("Entering discover2 settings reset BFF");
		return handleResponse(feignClient.discover2SettingsReset(authorization, RequestHeaderUtil.getIp()));
	}
}
