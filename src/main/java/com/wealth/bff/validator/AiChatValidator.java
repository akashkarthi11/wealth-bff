package com.wealth.bff.validator;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;

// Edge check only: the question is not empty and not longer than the limit.
public final class AiChatValidator {

	private AiChatValidator() {
	}

	public static void validate(String prompt) {
		if (prompt == null || prompt.isBlank() || prompt.length() > WealthConstants.AI_CHAT_PROMPT_MAX) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}
}
