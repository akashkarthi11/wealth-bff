package com.wealth.bff.validator;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.IndstocksSaveRequestDto;

// Edge checks only: something is sent, and nothing is over 500 characters or holds a control character. The BSS checks the values themselves. A value is never put in the error.
public final class IndstocksValidator {

	private IndstocksValidator() {
	}

	public static void validateSave(IndstocksSaveRequestDto request) {
		if (request == null || blank(request.getToken()) && blank(request.getClientId()) && blank(request.getMpin()) && blank(request.getTotpSecret()) || bad(request.getToken()) || bad(request.getClientId())
				|| bad(request.getMpin()) || bad(request.getTotpSecret())) {
			throw new KarthiException(BaseError.PROVIDER_INVALID);
		}
	}

	private static boolean blank(String value) {
		return value == null || value.isBlank();
	}

	private static boolean bad(String value) {
		return value != null && (value.length() > WealthConstants.INDSTOCKS_TOKEN_EDGE_MAX || value.trim().chars().anyMatch(c -> c < ' ' || c == 127));
	}
}
