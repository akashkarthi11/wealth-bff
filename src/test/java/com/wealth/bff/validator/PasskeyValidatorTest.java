package com.wealth.bff.validator;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.passkey.PasskeyFinishRequestDto;
import com.wealth.common.model.dto.passkey.PasskeyStartRequestDto;

class PasskeyValidatorTest {

	private static PasskeyFinishRequestDto good() {
		PasskeyFinishRequestDto request = new PasskeyFinishRequestDto();
		request.setOrigin("https://wealthapp-pro.vercel.app");
		request.setChallengeId("22222222-2222-2222-2222-222222222222");
		request.setCredential("{}");
		return request;
	}

	@Test
	void startNeedsAnOrigin() {
		PasskeyStartRequestDto request = new PasskeyStartRequestDto();
		assertThrows(KarthiException.class, () -> PasskeyValidator.validateStart(request));
		assertThrows(KarthiException.class, () -> PasskeyValidator.validateStart(null));
		request.setOrigin("https://wealthapp-pro.vercel.app");
		PasskeyValidator.validateStart(request);
	}

	@Test
	void finishChecksSizesAndPresence() {
		PasskeyValidator.validateFinish(good());
		PasskeyFinishRequestDto noCredential = good();
		noCredential.setCredential(" ");
		assertThrows(KarthiException.class, () -> PasskeyValidator.validateFinish(noCredential));
		PasskeyFinishRequestDto longLabel = good();
		longLabel.setLabel("x".repeat(41));
		assertThrows(KarthiException.class, () -> PasskeyValidator.validateFinish(longLabel));
		PasskeyFinishRequestDto huge = good();
		huge.setCredential("x".repeat(20001));
		assertThrows(KarthiException.class, () -> PasskeyValidator.validateFinish(huge));
	}

	@Test
	void removeNeedsAnId() {
		assertThrows(KarthiException.class, () -> PasskeyValidator.validateId(new IdRequestDto()));
	}
}
