package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfOrderBlockContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.invest.OrderBlockBoardDto;
import com.wealth.common.model.dto.invest.OrderBlockRequestDto;
import com.wealth.common.model.dto.invest.OrderBlockResultDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class OrderBlockController extends WealthBaseController implements IfOrderBlockContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(OrderBlockController.class);

	private final WealthFeignClient feignClient;

	public OrderBlockController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<OrderBlockResultDto, Void>> scan(String authorization, OrderBlockRequestDto request) throws KarthiException {
		LOGGER.info("Entering order block scan BFF");
		return handleResponse(feignClient.orderBlockScan(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<OrderBlockBoardDto, Void>> board(String authorization) throws KarthiException {
		LOGGER.info("Entering order block board BFF");
		return handleResponse(feignClient.orderBlockBoard(authorization, RequestHeaderUtil.getIp()));
	}
}
