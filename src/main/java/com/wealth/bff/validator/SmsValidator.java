package com.wealth.bff.validator;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.sms.SmsDeviceCreateRequestDto;
import com.wealth.common.model.dto.sms.SmsMessageDto;
import com.wealth.common.model.dto.sms.SmsPhoneStatusDto;
import com.wealth.common.model.dto.sms.SmsPushRequestDto;

// Edge checks only: field lengths and a bounded list. The BSS checks the token, reads the messages and decides what each one is.
public final class SmsValidator {

	private SmsValidator() {
	}

	public static void validateCreate(SmsDeviceCreateRequestDto request) {
		if (request == null || request.getLabel() == null || request.getLabel().length() > WealthConstants.SMS_LABEL_MAX_LENGTH * 2) {
			throw new KarthiException(BaseError.SMS_LABEL_INVALID);
		}
	}

	public static void validateId(IdRequestDto request) {
		if (request == null || request.getId() == null || request.getId().length() != WealthConstants.USAGE_USER_ID_LENGTH) {
			throw new KarthiException(BaseError.SMS_DEVICE_NOT_FOUND);
		}
	}

	// The phone's own status lines are short; anything longer is not from the app.
	public static void validateStatus(SmsPhoneStatusDto status) {
		if (status == null) {
			return;
		}
		if (tooLong(status.getAppVersion(), WealthConstants.SMS_STATUS_LINE_MAX_LENGTH) || tooLong(status.getAutoSending(), WealthConstants.SMS_STATUS_LINE_MAX_LENGTH)
				|| tooLong(status.getLastSeen(), WealthConstants.SMS_STATUS_LINE_MAX_LENGTH) || tooLong(status.getLastSync(), WealthConstants.SMS_STATUS_LINE_MAX_LENGTH)) {
			throw new KarthiException(BaseError.SMS_PUSH_INVALID);
		}
	}

	private static boolean tooLong(String value, int max) {
		return value != null && value.length() > max;
	}

	// A wrong token shape gets the same refusal as an unknown token.
	public static void validateToken(String token) {
		if (token == null || token.length() > WealthConstants.SMS_TOKEN_MAX_LENGTH || !token.matches("[A-Za-z0-9_-]+")) {
			throw new KarthiException(BaseError.SMS_TOKEN_INVALID);
		}
	}

	// Edge check of a bank word and a sender name; the BSS decides whether the bank is the owner's and whether the name is new.
	public static void validateSender(String bank, String sender) {
		if (bank == null || bank.isBlank() || bank.length() > WealthConstants.SMS_BANK_WORD_MAX_LENGTH) {
			throw new KarthiException(BaseError.SMS_BANK_UNKNOWN);
		}
		if (sender == null || sender.isBlank() || sender.length() > WealthConstants.SMS_SENDER_NAME_MAX_LENGTH) {
			throw new KarthiException(BaseError.SMS_SENDER_INVALID);
		}
	}

	// The phone's report of what it sent: a short list of message ids with the result and a bounded reason.
	public static void validateSent(com.wealth.common.model.dto.sms.SmsSentRequestDto request) {
		validateToken(request == null ? null : request.getToken());
		validateStatus(request.getStatus());
		if (request.getResults() == null || request.getResults().isEmpty() || request.getResults().size() > WealthConstants.SMS_SENT_MAX) {
			throw new KarthiException(BaseError.SMS_PUSH_INVALID);
		}
		for (com.wealth.common.model.dto.sms.SmsSentResultDto one : request.getResults()) {
			if (one == null || one.getId() == null || one.getId().length() != WealthConstants.USAGE_USER_ID_LENGTH || tooLong(one.getError(), WealthConstants.SMS_SENT_ERROR_MAX)) {
				throw new KarthiException(BaseError.SMS_PUSH_INVALID);
			}
		}
	}

	public static void validatePush(SmsPushRequestDto request) {
		validateToken(request == null ? null : request.getToken());
		validateStatus(request.getStatus());
		if (request.getMessages() == null || request.getMessages().isEmpty() || request.getMessages().size() > WealthConstants.SMS_PUSH_MAX) {
			throw new KarthiException(BaseError.SMS_PUSH_INVALID);
		}
		for (SmsMessageDto message : request.getMessages()) {
			if (message == null || (message.getSender() != null && message.getSender().length() > WealthConstants.SMS_SENDER_MAX_LENGTH)
					|| (message.getBody() != null && message.getBody().length() > WealthConstants.SMS_BODY_MAX_LENGTH)) {
				throw new KarthiException(BaseError.SMS_PUSH_INVALID);
			}
		}
	}
}
