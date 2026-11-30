package com.wealth.bff.validator;

import java.util.regex.Pattern;

import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.interest.InterestAccountRequestDto;

// Edge checks only: shapes and lengths. The BSS checks that the account is the caller's, the frequency, the rate, the dates and the deposit terms.
public final class InterestValidator {

	private static final Pattern ID_SHAPE = Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
	private static final int WORD_MAX = 30;
	private static final int DATE_MAX = 10;

	private InterestValidator() {
	}

	public static void validateAccount(InterestAccountRequestDto request) {
		if (request == null || request.getAccountId() == null || !ID_SHAPE.matcher(request.getAccountId()).matches()
				|| (request.getPayoutAccountId() != null && !ID_SHAPE.matcher(request.getPayoutAccountId()).matches()) || tooLong(request.getCreditFrequency(), WORD_MAX)
				|| tooLong(request.getRecordMode(), WORD_MAX) || tooLong(request.getCreditAnchor(), DATE_MAX) || tooLong(request.getEffectiveFrom(), DATE_MAX)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	private static boolean tooLong(String value, int max) {
		return value != null && value.length() > max;
	}
}
