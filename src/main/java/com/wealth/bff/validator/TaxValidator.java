package com.wealth.bff.validator;

import java.math.BigDecimal;
import java.util.Arrays;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.tax.TaxInputsDto;
import com.wealth.common.model.dto.tax.TaxRequestDto;

// Edge checks only: shapes and ranges. The BSS knows which tax years exist and checks every value again.
public final class TaxValidator {

	private TaxValidator() {
	}

	public static void validateRequest(TaxRequestDto request) {
		if (request == null || !year(request.getTaxYear())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateInputs(TaxInputsDto request) {
		if (request == null || !year(request.getTaxYear())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		boolean bad = Arrays.asList(request.getGrossSalary(), request.getTdsSalary(), request.getProfessionalTax(), request.getHraExemption(), request.getTdsOther(), request.getAdvanceTaxPaid(),
				request.getDeduction80c(), request.getDeduction80d(), request.getDeduction80ccd1b(), request.getHomeLoanInterest(), request.getDeductionOther(), request.getStcgEquity(),
				request.getLtcgEquity(), request.getStcgOther(), request.getLtcgOther()).stream().anyMatch(TaxValidator::badAmount);
		if (bad) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateHoldingDate(com.wealth.common.model.dto.tax.TaxHoldingDateDto request) {
		if (request == null || !year(request.getTaxYear()) || !uuid(request.getAccountId()) || !uuid(request.getInstrumentId()) || (request.getBoughtOn() != null && request.getBoughtOn().length() > 10)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	private static boolean uuid(String value) {
		return value != null && value.length() == 36;
	}

	private static boolean year(int value) {
		return value >= WealthConstants.TAX_YEAR_EDGE_MIN && value <= WealthConstants.TAX_YEAR_EDGE_MAX;
	}

	private static boolean badAmount(BigDecimal value) {
		return value != null && (value.signum() < 0 || value.compareTo(WealthConstants.TAX_AMOUNT_EDGE_MAX) > 0);
	}
}
