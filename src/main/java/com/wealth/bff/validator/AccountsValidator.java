package com.wealth.bff.validator;

import java.util.regex.Pattern;

import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.AccountIdRequestDto;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.account.AccountCreateRequestDto;
import com.wealth.common.model.dto.account.BalanceRecordRequestDto;
import com.wealth.common.model.dto.account.FdTermsRequestDto;
import com.wealth.bff.constants.WealthConstants;

// Edge checks only: the id has the shape of an account id. Whether it is the caller's account is decided in the BSS.
public final class AccountsValidator {

	private static final Pattern UUID = Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");

	private AccountsValidator() {
	}

	public static void validateId(IdRequestDto request) {
		check(request == null ? null : request.getId());
	}

	public static void validateNetWorthRange(com.wealth.common.model.dto.account.NetWorthHistoryRequestDto request) {
		String range = request == null ? null : request.getRange();
		if (!"1M".equals(range) && !"3M".equals(range) && !"6M".equals(range) && !"1Y".equals(range) && !"ALL".equals(range)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateAccountId(AccountIdRequestDto request) {
		check(request == null ? null : request.getAccountId());
	}

	// Edge check of a new account: a request with a type, an institution and a name of sane length, and a currency of three letters when one is given. The BSS checks the rest.
	public static void validateCreate(AccountCreateRequestDto request) {
		if (request == null || tooLong(request.getSubtype(), WealthConstants.ACCOUNT_SUBTYPE_MAX_LENGTH, true) || tooLong(request.getInstitution(), WealthConstants.ACCOUNT_TEXT_MAX_LENGTH, true)
				|| tooLong(request.getName(), WealthConstants.ACCOUNT_TEXT_MAX_LENGTH, true) || tooLong(request.getMaskedIdentifier(), WealthConstants.ACCOUNT_MASK_MAX_LENGTH, false)
				|| (request.getCurrency() != null && !request.getCurrency().isBlank() && request.getCurrency().trim().length() != WealthConstants.ACCOUNT_CURRENCY_LENGTH)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	// Edge check of a balance to record: an account id, an amount, and a status and note of sane length. The BSS checks the account, the time and the rules.
	public static void validateBalance(BalanceRecordRequestDto request) {
		if (request == null || request.getAccountId() == null || !UUID.matcher(request.getAccountId()).matches() || request.getBalance() == null
				|| (request.getStatus() != null && request.getStatus().length() > WealthConstants.BALANCE_STATUS_MAX_LENGTH)
				|| (request.getNote() != null && request.getNote().length() > WealthConstants.BALANCE_NOTE_MAX_LENGTH)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	// Edge check only: an id, a name and an institution of sane length, and a mask within its limit when sent.
	public static void validateUpdate(com.wealth.common.model.dto.account.AccountUpdateRequestDto request) {
		if (request == null || request.getAccountId() == null || !UUID.matcher(request.getAccountId()).matches() || tooLong(request.getInstitution(), WealthConstants.ACCOUNT_TEXT_MAX_LENGTH, true)
				|| tooLong(request.getName(), WealthConstants.ACCOUNT_TEXT_MAX_LENGTH, true) || tooLong(request.getMaskedIdentifier(), WealthConstants.ACCOUNT_MASK_MAX_LENGTH, false)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	// Edge check only: an id, and each day (when sent) from 1 to 31. The BSS checks that the account is the caller's card or loan.
	public static void validateBilling(com.wealth.common.model.dto.account.AccountBillingRequestDto request) {
		if (request == null || request.getAccountId() == null || !UUID.matcher(request.getAccountId()).matches() || outside(request.getBillDay()) || outside(request.getDueDay())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	// Edge check only: an id, and each amount (when sent) from 0 up to the largest the screen takes. The BSS checks that the account is the caller's credit card.
	public static void validateCard(com.wealth.common.model.dto.account.AccountCardRequestDto request) {
		if (request == null || request.getAccountId() == null || !UUID.matcher(request.getAccountId()).matches() || badAmount(request.getCreditLimit()) || badAmount(request.getBilledAmount())
				|| badAmount(request.getUnbilledAmount())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	private static boolean badAmount(java.math.BigDecimal amount) {
		return amount != null && (amount.signum() < 0 || amount.compareTo(java.math.BigDecimal.valueOf(WealthConstants.CARD_AMOUNT_MAX)) > 0);
	}

	private static boolean outside(Integer day) {
		return day != null && (day < 1 || day > WealthConstants.BILLING_DAY_MAX);
	}

	public static void validateFdTerms(FdTermsRequestDto request) {
		if (request == null || request.getFdTerms() == null || request.getAccountId() == null || !UUID.matcher(request.getAccountId()).matches()) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	private static boolean tooLong(String value, int max, boolean required) {
		return value == null ? required : (required && value.isBlank()) || value.trim().length() > max;
	}

	private static void check(String id) {
		if (id == null || !UUID.matcher(id).matches()) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}
}
