package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfClaudeWorkContract;
import com.wealth.bff.validator.ClaudeWorkValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.claudework.ClaudeWorkAddRequestDto;
import com.wealth.common.model.dto.claudework.ClaudeWorkResultDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class ClaudeWorkController extends WealthBaseController implements IfClaudeWorkContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(ClaudeWorkController.class);

	private final WealthFeignClient feignClient;

	public ClaudeWorkController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<ClaudeWorkResultDto, Void>> list(String authorization) throws KarthiException {
		LOGGER.info("Entering claude work list BFF");
		return handleResponse(feignClient.claudeWorkList(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<ClaudeWorkResultDto.Item, Void>> add(String authorization, ClaudeWorkAddRequestDto request) throws KarthiException {
		LOGGER.info("Entering claude work add BFF");
		ClaudeWorkValidator.validateAdd(request);
		return handleResponse(feignClient.claudeWorkAdd(authorization, RequestHeaderUtil.getIp(), request));
	}
}
