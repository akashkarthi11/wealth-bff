package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfBondsContract;
import com.wealth.bff.validator.BondsValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.invest.BondDto;
import com.wealth.common.model.dto.invest.BondListDto;
import com.wealth.common.model.dto.invest.BondLookupDto;
import com.wealth.common.model.dto.invest.BondLookupRequestDto;
import com.wealth.common.model.dto.invest.BondSaveRequestDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class BondsController extends WealthBaseController implements IfBondsContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(BondsController.class);

	private final WealthFeignClient feignClient;

	public BondsController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<BondListDto, Void>> bondList(String authorization) throws KarthiException {
		LOGGER.info("Entering bondList BFF");
		return handleResponse(feignClient.investmentsBondList(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<BondLookupDto, Void>> bondLookup(String authorization, BondLookupRequestDto request) throws KarthiException {
		LOGGER.info("Entering bondLookup BFF");
		BondsValidator.validateLookup(request);
		return handleResponse(feignClient.investmentsBondLookup(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<BondDto, Void>> bondSave(String authorization, BondSaveRequestDto request) throws KarthiException {
		LOGGER.info("Entering bondSave BFF");
		BondsValidator.validateSave(request);
		return handleResponse(feignClient.investmentsBondSave(authorization, RequestHeaderUtil.getIp(), request));
	}
}
