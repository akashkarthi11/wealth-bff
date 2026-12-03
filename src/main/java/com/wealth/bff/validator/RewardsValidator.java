package com.wealth.bff.validator;

import java.util.regex.Pattern;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.reward.OfferDto;

// Edge checks only: shapes and lengths. The BSS checks every value and that the offer and the account are the caller's.
public final class RewardsValidator {

	private static final Pattern ID_SHAPE = Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
	private static final int DATE_MAX = 10;
	private static final int GROUP_MAX = 40;

	private RewardsValidator() {
	}

	public static void validateOffer(OfferDto request) {
		if (request == null || !id(request.getAccountId()) || (request.getId() != null && !id(request.getId())) || blank(request.getTitle()) || tooLong(request.getTitle(), WealthConstants.OFFER_TITLE_EDGE_MAX)
				|| tooLong(request.getMerchants(), WealthConstants.OFFER_LIST_EDGE_MAX) || tooLong(request.getWeekdays(), WealthConstants.OFFER_WORD_EDGE_MAX) || tooLong(request.getPaymentMode(), WealthConstants.OFFER_WORD_EDGE_MAX)
				|| tooLong(request.getBenefitType(), WealthConstants.OFFER_WORD_EDGE_MAX) || tooLong(request.getRewardUnit(), WealthConstants.OFFER_WORD_EDGE_MAX)
				|| tooLong(request.getFrequency(), WealthConstants.OFFER_WORD_EDGE_MAX) || tooLong(request.getPeriod(), WealthConstants.OFFER_WORD_EDGE_MAX)
				|| tooLong(request.getVerifyStatus(), WealthConstants.OFFER_WORD_EDGE_MAX) || tooLong(request.getApplyMode(), WealthConstants.OFFER_WORD_EDGE_MAX) || tooLong(request.getValidFrom(), DATE_MAX)
				|| tooLong(request.getValidTo(), DATE_MAX) || tooLong(request.getExclusiveGroup(), GROUP_MAX) || tooLong(request.getNotes(), WealthConstants.OFFER_NOTES_EDGE_MAX)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateDelete(IdRequestDto request) {
		if (request == null || !id(request.getId())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	private static boolean id(String value) {
		return value != null && ID_SHAPE.matcher(value).matches();
	}

	private static boolean blank(String value) {
		return value == null || value.isBlank();
	}

	private static boolean tooLong(String value, int max) {
		return value != null && value.length() > max;
	}
}
