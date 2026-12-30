package com.wealth.bff.validator;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.GrowwSaveRequestDto;

// Edge checks only: something is sent, and nothing is over 2000 characters or holds a control character. The BSS checks the values themselves. A value is never put in the error.
public final class GrowwValidator {

	private GrowwValidator() {
	}

	public static void validateSave(GrowwSaveRequestDto request) {
		if (request == null || blank(request.getToken()) && blank(request.getApiKey()) && blank(request.getTotpSecret()) || bad(request.getToken()) || bad(request.getApiKey()) || bad(request.getTotpSecret())) {
			throw new KarthiException(BaseError.PROVIDER_INVALID);
		}
	}

	private static boolean blank(String value) {
		return value == null || value.isBlank();
	}

	private static boolean bad(String value) {
		return value != null && (value.length() > WealthConstants.GROWW_VALUE_EDGE_MAX || value.trim().chars().anyMatch(c -> c < ' ' || c == 127));
	}
}
