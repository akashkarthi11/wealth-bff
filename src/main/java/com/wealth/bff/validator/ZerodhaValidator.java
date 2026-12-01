package com.wealth.bff.validator;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.ZerodhaSaveRequestDto;
import com.wealth.common.model.dto.admin.ZerodhaSessionRequestDto;

// Edge checks only: a body is there and nothing is too long or holds a control character. The BSS checks the values themselves.
public final class ZerodhaValidator {

	private ZerodhaValidator() {
	}

	public static void validateSave(ZerodhaSaveRequestDto request) {
		if (request == null || bad(request.getApiKey(), WealthConstants.ZERODHA_VALUE_EDGE_MAX) || bad(request.getApiSecret(), WealthConstants.ZERODHA_VALUE_EDGE_MAX)) {
			throw new KarthiException(BaseError.PROVIDER_INVALID);
		}
	}

	public static void validateSession(ZerodhaSessionRequestDto request) {
		if (request == null || request.getRequestToken() == null || request.getRequestToken().isBlank() || bad(request.getRequestToken(), WealthConstants.ZERODHA_TOKEN_EDGE_MAX)) {
			throw new KarthiException(BaseError.PROVIDER_INVALID);
		}
	}

	private static boolean bad(String value, int max) {
		return value != null && (value.length() > max || value.chars().anyMatch(c -> c < ' ' || c == 127));
	}
}
