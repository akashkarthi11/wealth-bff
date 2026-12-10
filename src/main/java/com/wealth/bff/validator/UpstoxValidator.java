package com.wealth.bff.validator;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.UpstoxSaveRequestDto;
import com.wealth.common.model.dto.admin.UpstoxSessionRequestDto;

// Edge checks only: a body is there and nothing is too long or holds a control character. The BSS checks the values themselves.
public final class UpstoxValidator {

	private UpstoxValidator() {
	}

	public static void validateSave(UpstoxSaveRequestDto request) {
		if (request == null || bad(request.getApiKey(), WealthConstants.UPSTOX_VALUE_EDGE_MAX) || bad(request.getApiSecret(), WealthConstants.UPSTOX_VALUE_EDGE_MAX)
				|| bad(request.getRedirectUri(), WealthConstants.UPSTOX_REDIRECT_EDGE_MAX) || bad(request.getPin(), WealthConstants.UPSTOX_VALUE_EDGE_MAX)
				|| bad(request.getTotpSecret(), WealthConstants.UPSTOX_VALUE_EDGE_MAX)) {
			throw new KarthiException(BaseError.PROVIDER_INVALID);
		}
	}

	public static void validateSession(UpstoxSessionRequestDto request) {
		if (request == null || request.getCode() == null || request.getCode().isBlank() || bad(request.getCode(), WealthConstants.UPSTOX_TOKEN_EDGE_MAX)) {
			throw new KarthiException(BaseError.PROVIDER_INVALID);
		}
	}

	private static boolean bad(String value, int max) {
		return value != null && (value.length() > max || value.chars().anyMatch(c -> c < ' ' || c == 127));
	}
}
