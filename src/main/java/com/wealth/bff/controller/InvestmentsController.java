package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfInvestmentsContract;
import com.wealth.bff.validator.InvestmentsValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.invest.HoldingDto;
import com.wealth.common.model.dto.invest.HoldingSaveRequestDto;
import com.wealth.common.model.dto.invest.InvestmentsDto;
import com.wealth.common.model.dto.invest.PriceHistoryDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class InvestmentsController extends WealthBaseController implements IfInvestmentsContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(InvestmentsController.class);

	private final WealthFeignClient feignClient;

	public InvestmentsController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<InvestmentsDto, Void>> refresh(String authorization) throws KarthiException {
		LOGGER.info("Entering refresh BFF");
		return handleResponse(feignClient.investmentsRefresh(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<PriceHistoryDto, Void>> priceHistory(String authorization) throws KarthiException {
		LOGGER.info("Entering priceHistory BFF");
		return handleResponse(feignClient.investmentsPriceHistory(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<com.wealth.common.model.dto.invest.PriceChartDto, Void>> priceCloses(String authorization, com.wealth.common.model.dto.invest.PriceChartRequestDto request)
			throws KarthiException {
		LOGGER.info("Entering priceCloses BFF");
		InvestmentsValidator.validatePriceChart(request);
		return handleResponse(feignClient.investmentsPriceCloses(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<HoldingDto, Void>> saveHolding(String authorization, HoldingSaveRequestDto request) throws KarthiException {
		LOGGER.info("Entering saveHolding BFF");
		InvestmentsValidator.validateHolding(request);
		return handleResponse(feignClient.investmentsSaveHolding(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<InvestmentsDto, Void>> closeHolding(String authorization, com.wealth.common.model.dto.invest.HoldingCloseRequestDto request) throws KarthiException {
		LOGGER.info("Entering closeHolding BFF");
		InvestmentsValidator.validateHoldingClose(request);
		return handleResponse(feignClient.investmentsCloseHolding(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<InvestmentsDto, Void>> list(String authorization) throws KarthiException {
		LOGGER.info("Entering list BFF");
		return handleResponse(feignClient.investmentsList(authorization, RequestHeaderUtil.getIp()));
	}
}
