package com.wealth.bff.validator;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.invest.BondLookupRequestDto;
import com.wealth.common.model.dto.invest.BondSaveRequestDto;

// Edge checks only: a query of sane length, and a bond that carries a holding of sane shape and its terms. The BSS checks the terms, the dates and the account.
public final class BondsValidator {

	private BondsValidator() {
	}

	public static void validateLookup(BondLookupRequestDto request) {
		if (request == null || request.getQuery() == null || request.getQuery().isBlank() || request.getQuery().trim().length() > WealthConstants.BOND_QUERY_MAX_LENGTH) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	// A preview may come before the name is typed, so the holding's own checks are left to the save.
	public static void validateSave(BondSaveRequestDto request) {
		if (request == null || request.getHolding() == null || request.getTerms() == null) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		if (!request.isPreviewOnly()) {
			InvestmentsValidator.validateHolding(request.getHolding());
		}
	}
}
