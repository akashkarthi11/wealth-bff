package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfInterestContract;
import com.wealth.bff.validator.InterestValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.interest.InterestAccountRequestDto;
import com.wealth.common.model.dto.interest.InterestAccountResultDto;
import com.wealth.common.model.dto.interest.InterestViewDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class InterestController extends WealthBaseController implements IfInterestContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(InterestController.class);

	private final WealthFeignClient feignClient;

	public InterestController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<InterestViewDto, Void>> view(String authorization) throws KarthiException {
		LOGGER.info("Entering view BFF");
		return handleResponse(feignClient.interestView(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<InterestAccountResultDto, Void>> updateAccount(String authorization, InterestAccountRequestDto request) throws KarthiException {
		LOGGER.info("Entering updateAccount BFF");
		InterestValidator.validateAccount(request);
		return handleResponse(feignClient.interestUpdateAccount(authorization, RequestHeaderUtil.getIp(), request));
	}
}
