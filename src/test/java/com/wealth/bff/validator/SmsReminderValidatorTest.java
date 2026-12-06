package com.wealth.bff.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.people.ReminderSendRequestDto;
import com.wealth.common.model.dto.sms.SmsSentRequestDto;
import com.wealth.common.model.dto.sms.SmsSentResultDto;

// The SMS reminder calls are checked at the edge: one named person, and a short bounded report from the phone.
class SmsReminderValidatorTest {

	private static final String TOKEN = "abcdefghijklmnopqrstuvwxyz0123456789ABCDEFG";
	private static final String ID = "44444444-4444-4444-8444-444444444444";

	private static ReminderSendRequestDto person(String id) {
		ReminderSendRequestDto request = new ReminderSendRequestDto();
		request.setPersonId(id);
		return request;
	}

	private static SmsSentResultDto one(String id, String error) {
		SmsSentResultDto result = new SmsSentResultDto();
		result.setId(id);
		result.setError(error);
		return result;
	}

	private static SmsSentRequestDto sent(String token, List<SmsSentResultDto> results) {
		SmsSentRequestDto request = new SmsSentRequestDto();
		request.setToken(token);
		request.setResults(results);
		return request;
	}

	@Test
	void anSmsReminderNeedsOneNamedPerson() {
		assertDoesNotThrow(() -> PeopleValidator.validateSmsReminder(person(ID)));
		assertThrows(KarthiException.class, () -> PeopleValidator.validateSmsReminder(person(null)));
		assertThrows(KarthiException.class, () -> PeopleValidator.validateSmsReminder(person("abc")));
		assertThrows(KarthiException.class, () -> PeopleValidator.validateSmsReminder(null));
	}

	@Test
	void theDayToSendOnIsEmptyOrYyyyMmDd() {
		ReminderSendRequestDto request = person(ID);
		assertDoesNotThrow(() -> PeopleValidator.validateSmsReminder(request));
		request.setSendOn("");
		assertDoesNotThrow(() -> PeopleValidator.validateSmsReminder(request));
		request.setSendOn("2026-12-10");
		assertDoesNotThrow(() -> PeopleValidator.validateSmsReminder(request));
		request.setSendOn("10/12/2026");
		assertThrows(KarthiException.class, () -> PeopleValidator.validateSmsReminder(request));
		request.setSendOn("2026-12-10; drop table");
		assertThrows(KarthiException.class, () -> PeopleValidator.validateSmsReminder(request));
	}

	@Test
	void aSentReportNeedsATokenAndAShortListOfIds() {
		assertDoesNotThrow(() -> SmsValidator.validateSent(sent(TOKEN, new ArrayList<>(List.of(one(ID, null))))));
		assertThrows(KarthiException.class, () -> SmsValidator.validateSent(sent("bad token!", new ArrayList<>(List.of(one(ID, null))))));
		assertThrows(KarthiException.class, () -> SmsValidator.validateSent(sent(TOKEN, null)));
		assertThrows(KarthiException.class, () -> SmsValidator.validateSent(sent(TOKEN, new ArrayList<>())));
		assertThrows(KarthiException.class, () -> SmsValidator.validateSent(sent(TOKEN, new ArrayList<>(List.of(one("short", null))))));
		assertThrows(KarthiException.class, () -> SmsValidator.validateSent(sent(TOKEN, new ArrayList<>(List.of(one(ID, "x".repeat(600)))))));
		List<SmsSentResultDto> many = new ArrayList<>();
		for (int i = 0; i < 11; i++) {
			many.add(one(ID, null));
		}
		assertThrows(KarthiException.class, () -> SmsValidator.validateSent(sent(TOKEN, many)));
		assertThrows(KarthiException.class, () -> SmsValidator.validateSent(null));
	}
}
