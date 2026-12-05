package com.wealth.bff.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.people.PersonSaveRequestDto;
import com.wealth.common.model.dto.people.ReminderSendRequestDto;

// The mobile number and the email of a person are checked at the edge before the BSS sees them.
class PeopleContactValidatorTest {

	private static PersonSaveRequestDto with(String mobile, String email) {
		PersonSaveRequestDto request = new PersonSaveRequestDto();
		request.setMobile(mobile);
		request.setEmail(email);
		return request;
	}

	@Test
	void aGoodMobileAndEmailPassAndEmptyClears() {
		assertDoesNotThrow(() -> PeopleValidator.validateSave(with("+91 98765-43210", "arun@example.com")));
		assertDoesNotThrow(() -> PeopleValidator.validateSave(with("", "")));
		assertDoesNotThrow(() -> PeopleValidator.validateSave(with(null, null)));
	}

	@Test
	void aBadMobileOrEmailIsRefused() {
		assertThrows(KarthiException.class, () -> PeopleValidator.validateSave(with("12345", null)));
		assertThrows(KarthiException.class, () -> PeopleValidator.validateSave(with("98765abc10", null)));
		assertThrows(KarthiException.class, () -> PeopleValidator.validateSave(with("+" + "9".repeat(60), null)));
		assertThrows(KarthiException.class, () -> PeopleValidator.validateSave(with(null, "nobody")));
		assertThrows(KarthiException.class, () -> PeopleValidator.validateSave(with(null, "a b@example.com")));
		assertThrows(KarthiException.class, () -> PeopleValidator.validateSave(with(null, "a".repeat(300) + "@example.com")));
	}

	@Test
	void aReminderIdThatIsTooLongIsRefused() {
		ReminderSendRequestDto request = new ReminderSendRequestDto();
		request.setPersonId("x".repeat(100));
		assertThrows(KarthiException.class, () -> PeopleValidator.validateReminder(request));
		assertDoesNotThrow(() -> PeopleValidator.validateReminder(null));
		assertDoesNotThrow(() -> PeopleValidator.validateReminder(new ReminderSendRequestDto()));
	}
}
