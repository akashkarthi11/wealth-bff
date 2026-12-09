package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfLifeContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.life.LifePlannerAnswersDto;
import com.wealth.common.model.dto.life.LifePlannerDto;
import com.wealth.common.model.dto.life.LifePlannerResultDto;
import com.wealth.common.model.dto.life.LifeViewDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class LifeController extends WealthBaseController implements IfLifeContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(LifeController.class);

	private final WealthFeignClient feignClient;

	public LifeController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<LifeViewDto, Void>> view(String authorization) throws KarthiException {
		LOGGER.info("Entering AI Life view BFF");
		return handleResponse(feignClient.lifeView(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<LifeViewDto, Void>> plan(String authorization) throws KarthiException {
		LOGGER.info("Entering AI Life plan BFF");
		return handleResponse(feignClient.lifePlan(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<LifePlannerDto, Void>> plannerView(String authorization) throws KarthiException {
		LOGGER.info("Entering AI Life planner view BFF");
		return handleResponse(feignClient.lifePlannerView(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<LifePlannerResultDto, Void>> plannerCalc(String authorization, LifePlannerAnswersDto answers) throws KarthiException {
		LOGGER.info("Entering AI Life planner calc BFF");
		return handleResponse(feignClient.lifePlannerCalc(authorization, RequestHeaderUtil.getIp(), answers));
	}

	@Override
	public ResponseEntity<ApiResponse<LifePlannerResultDto, Void>> plannerSave(String authorization, LifePlannerAnswersDto answers) throws KarthiException {
		LOGGER.info("Entering AI Life planner save BFF");
		return handleResponse(feignClient.lifePlannerSave(authorization, RequestHeaderUtil.getIp(), answers));
	}

	@Override
	public ResponseEntity<ApiResponse<LifePlannerDto, Void>> plannerDelete(String authorization) throws KarthiException {
		LOGGER.info("Entering AI Life planner delete BFF");
		return handleResponse(feignClient.lifePlannerDelete(authorization, RequestHeaderUtil.getIp()));
	}
}
