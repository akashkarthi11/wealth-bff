package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfTaxContract;
import com.wealth.bff.validator.TaxValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.tax.TaxInputsDto;
import com.wealth.common.model.dto.tax.TaxRequestDto;
import com.wealth.common.model.dto.tax.TaxSummaryDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class TaxController extends WealthBaseController implements IfTaxContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(TaxController.class);

	private final WealthFeignClient feignClient;

	public TaxController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<TaxSummaryDto, Void>> summary(String authorization, TaxRequestDto request) throws KarthiException {
		LOGGER.info("Entering tax summary BFF");
		TaxValidator.validateRequest(request);
		return handleResponse(feignClient.taxSummary(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<TaxSummaryDto, Void>> saveInputs(String authorization, TaxInputsDto request) throws KarthiException {
		LOGGER.info("Entering tax saveInputs BFF");
		TaxValidator.validateInputs(request);
		return handleResponse(feignClient.taxInputsSave(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<TaxSummaryDto, Void>> saveHoldingDate(String authorization, com.wealth.common.model.dto.tax.TaxHoldingDateDto request) throws KarthiException {
		LOGGER.info("Entering tax saveHoldingDate BFF");
		TaxValidator.validateHoldingDate(request);
		return handleResponse(feignClient.taxHoldingDateSave(authorization, RequestHeaderUtil.getIp(), request));
	}
}
