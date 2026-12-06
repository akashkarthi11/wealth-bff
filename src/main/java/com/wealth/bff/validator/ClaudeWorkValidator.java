package com.wealth.bff.validator;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.claudework.ClaudeWorkAddRequestDto;

public final class ClaudeWorkValidator {

	private ClaudeWorkValidator() {
	}

	// The instruction must have text and fit in 1000 characters.
	public static void validateAdd(ClaudeWorkAddRequestDto request) {
		String instruction = request == null || request.getInstruction() == null ? "" : request.getInstruction().trim();
		if (instruction.isEmpty() || instruction.length() > WealthConstants.CLAUDE_WORK_INSTRUCTION_MAX) {
			throw new KarthiException(BaseError.CLAUDE_WORK_INVALID);
		}
	}
}
