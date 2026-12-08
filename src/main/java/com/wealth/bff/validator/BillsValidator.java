package com.wealth.bff.validator;

import java.util.regex.Pattern;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.bills.AlertConfirmRequestDto;
import com.wealth.common.model.dto.bills.SubscriptionLinkRequestDto;
import com.wealth.common.model.dto.bills.SubscriptionRequestDto;
import com.wealth.common.model.dto.bills.SubscriptionStatusRequestDto;

// Edge checks only: shapes and lengths. The BSS checks the amount, how often, the date, and that every id is the caller's.
public final class BillsValidator {

	private static final Pattern ID_SHAPE = Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
	private static final int DATE_MAX = 10;

	private BillsValidator() {
	}

	public static void validateConfirm(AlertConfirmRequestDto request) {
		if (request == null || !id(request.getAlertId()) || !id(request.getTransactionId())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateSkip(IdRequestDto request) {
		if (request == null || !id(request.getId())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateSubscription(SubscriptionRequestDto request) {
		if (request == null || request.getName() == null || request.getName().length() > WealthConstants.BILL_NAME_MAX_LENGTH || (request.getId() != null && !request.getId().isBlank() && !id(request.getId()))
				|| (request.getAccountId() != null && !request.getAccountId().isBlank() && !id(request.getAccountId())) || tooLong(request.getFrequency(), WealthConstants.BILL_WORD_MAX_LENGTH)
				|| tooLong(request.getNextDueOn(), DATE_MAX)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateStatus(SubscriptionStatusRequestDto request) {
		if (request == null || !id(request.getId()) || tooLong(request.getStatus(), WealthConstants.BILL_WORD_MAX_LENGTH)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateLink(SubscriptionLinkRequestDto request) {
		if (request == null || !id(request.getId()) || !id(request.getTransactionId())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	private static boolean id(String value) {
		return value != null && ID_SHAPE.matcher(value).matches();
	}

	private static boolean tooLong(String value, int max) {
		return value != null && value.length() > max;
	}
}
