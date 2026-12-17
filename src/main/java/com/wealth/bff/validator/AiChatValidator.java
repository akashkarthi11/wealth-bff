package com.wealth.bff.validator;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.aichat.AiChatRequestDto;

// Edge check only: a question of allowed length and at most the allowed earlier messages, each user or assistant. The BSS checks again.
public final class AiChatValidator {

	private AiChatValidator() {
	}

	public static void validate(AiChatRequestDto request) {
		if (request == null || badText(request.getPrompt())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		if (request.getHistory() == null) {
			return;
		}
		if (request.getHistory().size() > WealthConstants.AI_CHAT_HISTORY_MAX) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		for (AiChatRequestDto.Turn turn : request.getHistory()) {
			boolean known = turn != null && ("user".equals(turn.getRole()) || "assistant".equals(turn.getRole()));
			if (!known || badText(turn.getText())) {
				throw new KarthiException(BaseError.INVALID_REQUEST);
			}
		}
	}

	private static boolean badText(String text) {
		return text == null || text.isBlank() || text.length() > WealthConstants.AI_CHAT_PROMPT_MAX;
	}
}
