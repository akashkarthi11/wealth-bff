package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfRewardsContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.reward.RewardsViewDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class RewardsController extends WealthBaseController implements IfRewardsContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(RewardsController.class);

	private final WealthFeignClient feignClient;

	public RewardsController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<RewardsViewDto, Void>> view(String authorization) throws KarthiException {
		LOGGER.info("Entering rewards view BFF");
		return handleResponse(feignClient.rewardsView(authorization, RequestHeaderUtil.getIp()));
	}
}
