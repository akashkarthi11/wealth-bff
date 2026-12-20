package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.tax.TaxInputsDto;
import com.wealth.common.model.dto.tax.TaxRequestDto;
import com.wealth.common.model.dto.tax.TaxSummaryDto;

// The signed-in user's income tax estimate and investments for one tax year. Every call is for the caller's own data.
@RequestMapping(WealthConstants.TAX_BASE)
public interface IfTaxContract {

	@PostMapping(WealthConstants.TAX_SUMMARY)
	ResponseEntity<ApiResponse<TaxSummaryDto, Void>> summary(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody TaxRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.TAX_INPUTS_SAVE)
	ResponseEntity<ApiResponse<TaxSummaryDto, Void>> saveInputs(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody TaxInputsDto request) throws KarthiException;

	@PostMapping(WealthConstants.TAX_HOLDING_DATE_SAVE)
	ResponseEntity<ApiResponse<TaxSummaryDto, Void>> saveHoldingDate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody com.wealth.common.model.dto.tax.TaxHoldingDateDto request) throws KarthiException;
}
