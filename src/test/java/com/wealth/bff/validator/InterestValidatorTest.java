package com.wealth.bff.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.interest.InterestAccountRequestDto;

class InterestValidatorTest {

	private static final String ID = "22222222-2222-2222-2222-222222222222";

	private static InterestAccountRequestDto request() {
		InterestAccountRequestDto r = new InterestAccountRequestDto();
		r.setAccountId(ID);
		r.setCreditFrequency("monthly");
		return r;
	}

	private static void rejected(InterestAccountRequestDto r) {
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> InterestValidator.validateAccount(r)).getMessage());
	}

	@Test
	void aWellShapedRequestPasses() {
		assertDoesNotThrow(() -> InterestValidator.validateAccount(request()));
		InterestAccountRequestDto full = request();
		full.setPayoutAccountId(ID);
		full.setCreditAnchor("2026-11-01");
		full.setEffectiveFrom("2026-11-01");
		full.setRecordMode("day");
		assertDoesNotThrow(() -> InterestValidator.validateAccount(full));
	}

	@Test
	void theAccountIdMustBeAnId() {
		rejected(null);
		InterestAccountRequestDto none = request();
		none.setAccountId(null);
		rejected(none);
		InterestAccountRequestDto bad = request();
		bad.setAccountId("../etc");
		rejected(bad);
		InterestAccountRequestDto payout = request();
		payout.setPayoutAccountId("x");
		rejected(payout);
	}

	@Test
	void wordsAndDatesHaveALimit() {
		InterestAccountRequestDto word = request();
		word.setCreditFrequency("x".repeat(31));
		rejected(word);
		InterestAccountRequestDto mode = request();
		mode.setRecordMode("x".repeat(31));
		rejected(mode);
		InterestAccountRequestDto anchor = request();
		anchor.setCreditAnchor("2026-11-011");
		rejected(anchor);
		InterestAccountRequestDto from = request();
		from.setEffectiveFrom("2026-11-011");
		rejected(from);
	}
}
