package com.wealth.bff.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.account.AccountBillingRequestDto;

class AccountsValidatorBillingTest {

	private static final String ID = "22222222-2222-2222-2222-222222222222";

	private static AccountBillingRequestDto request(Integer bill, Integer due) {
		AccountBillingRequestDto r = new AccountBillingRequestDto();
		r.setAccountId(ID);
		r.setBillDay(bill);
		r.setDueDay(due);
		return r;
	}

	private static void rejected(AccountBillingRequestDto r) {
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> AccountsValidator.validateBilling(r)).getMessage());
	}

	@Test
	void daysFromOneToThirtyOneOrNoneArePassed() {
		assertDoesNotThrow(() -> AccountsValidator.validateBilling(request(5, 25)));
		assertDoesNotThrow(() -> AccountsValidator.validateBilling(request(1, 31)));
		assertDoesNotThrow(() -> AccountsValidator.validateBilling(request(null, null)));
		assertDoesNotThrow(() -> AccountsValidator.validateBilling(request(5, null)));
	}

	@Test
	void anIdAndDaysInsideTheMonthAreRequired() {
		rejected(null);
		rejected(request(0, 25));
		rejected(request(5, 32));
		rejected(request(-1, null));
		AccountBillingRequestDto noId = request(5, 25);
		noId.setAccountId(null);
		rejected(noId);
		AccountBillingRequestDto badId = request(5, 25);
		badId.setAccountId("../x");
		rejected(badId);
	}

	private static com.wealth.common.model.dto.account.AccountCardRequestDto card(String limit, String billed, String unbilled) {
		com.wealth.common.model.dto.account.AccountCardRequestDto r = new com.wealth.common.model.dto.account.AccountCardRequestDto();
		r.setAccountId(ID);
		r.setCreditLimit(limit == null ? null : new java.math.BigDecimal(limit));
		r.setBilledAmount(billed == null ? null : new java.math.BigDecimal(billed));
		r.setUnbilledAmount(unbilled == null ? null : new java.math.BigDecimal(unbilled));
		return r;
	}

	@Test
	void cardAmountsFromZeroUpToTheLargestOrNoneArePassed() {
		assertDoesNotThrow(() -> AccountsValidator.validateCard(card("100000", "12000.50", "0")));
		assertDoesNotThrow(() -> AccountsValidator.validateCard(card(null, null, null)));
	}

	@Test
	void aNegativeOrHugeCardAmountAndABadIdAreRefused() {
		for (com.wealth.common.model.dto.account.AccountCardRequestDto r : new com.wealth.common.model.dto.account.AccountCardRequestDto[] { null, card("-1", null, null), card(null, "20000000000", null), card(null, null, "-0.01") }) {
			assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> AccountsValidator.validateCard(r)).getMessage());
		}
		com.wealth.common.model.dto.account.AccountCardRequestDto bad = card("1", "1", "1");
		bad.setAccountId("../x");
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> AccountsValidator.validateCard(bad)).getMessage());
	}
}
