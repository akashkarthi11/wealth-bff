package com.wealth.bff.validator;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.passkey.PasskeyFinishRequestDto;
import com.wealth.common.model.dto.passkey.PasskeyStartRequestDto;

// Edge checks only: sizes and shape. The BSS checks the origin against its list and verifies the whole ceremony.
public final class PasskeyValidator {

	private PasskeyValidator() {
	}

	public static void validateStart(PasskeyStartRequestDto request) {
		if (request == null || !text(request.getOrigin(), WealthConstants.PASSKEY_ORIGIN_EDGE_MAX)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateFinish(PasskeyFinishRequestDto request) {
		if (request == null || !text(request.getOrigin(), WealthConstants.PASSKEY_ORIGIN_EDGE_MAX) || !text(request.getChallengeId(), WealthConstants.PASSKEY_ID_EDGE_MAX)
				|| !text(request.getCredential(), WealthConstants.PASSKEY_CREDENTIAL_EDGE_MAX)
				|| (request.getLabel() != null && request.getLabel().length() > WealthConstants.PASSKEY_LABEL_EDGE_MAX)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateId(IdRequestDto request) {
		if (request == null || !text(request.getId(), WealthConstants.PASSKEY_ID_EDGE_MAX)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	private static boolean text(String value, int max) {
		return value != null && !value.isBlank() && value.length() <= max;
	}
}
