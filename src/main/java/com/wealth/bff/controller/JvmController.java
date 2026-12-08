package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfJvmContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.admin.JvmCompactDto;
import com.wealth.common.model.dto.admin.JvmStatusDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class JvmController extends WealthBaseController implements IfJvmContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(JvmController.class);

	private final WealthFeignClient feignClient;

	public JvmController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<JvmStatusDto, Void>> status(String authorization) throws KarthiException {
		LOGGER.info("Entering jvm status BFF");
		return handleResponse(feignClient.jvmStatus(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<JvmCompactDto, Void>> compact(String authorization) throws KarthiException {
		LOGGER.info("Entering jvm compact BFF");
		return handleResponse(feignClient.jvmCompact(authorization, RequestHeaderUtil.getIp()));
	}
}
