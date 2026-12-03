package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfAdvisorContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.advisor.AdvisorListDto;
import com.wealth.common.model.dto.advisor.AdvisorRequestDto;
import com.wealth.common.model.dto.advisor.AdvisorRunDto;
import com.wealth.common.model.dto.advisor.AdvisorScorecardDto;
import com.wealth.common.model.dto.advisor.DiscoverListDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class AdvisorController extends WealthBaseController implements IfAdvisorContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(AdvisorController.class);

	private final WealthFeignClient feignClient;

	public AdvisorController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<AdvisorListDto, Void>> list(String authorization) throws KarthiException {
		LOGGER.info("Entering stock advisor list BFF");
		return handleResponse(feignClient.advisorList(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<AdvisorRunDto, Void>> run(String authorization, AdvisorRequestDto request) throws KarthiException {
		LOGGER.info("Entering stock advisor run BFF");
		return handleResponse(feignClient.advisorRun(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<AdvisorListDto, Void>> runAll(String authorization) throws KarthiException {
		LOGGER.info("Entering stock advisor run all BFF");
		return handleResponse(feignClient.advisorRunAll(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<AdvisorRunDto, Void>> detail(String authorization, AdvisorRequestDto request) throws KarthiException {
		LOGGER.info("Entering stock advisor detail BFF");
		return handleResponse(feignClient.advisorDetail(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<AdvisorScorecardDto, Void>> scorecard(String authorization) throws KarthiException {
		LOGGER.info("Entering stock advisor scorecard BFF");
		return handleResponse(feignClient.advisorScorecard(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<DiscoverListDto, Void>> discover(String authorization) throws KarthiException {
		LOGGER.info("Entering stock discovery list BFF");
		return handleResponse(feignClient.advisorDiscover(authorization, RequestHeaderUtil.getIp()));
	}
}
