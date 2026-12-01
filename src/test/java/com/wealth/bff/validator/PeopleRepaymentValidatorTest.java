package com.wealth.bff.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.people.AliasLinkRequestDto;
import com.wealth.common.model.dto.people.RepaymentDecideRequestDto;

class PeopleRepaymentValidatorTest {

	private static final String ID = "22222222-2222-2222-2222-222222222222";

	private static RepaymentDecideRequestDto decision(String transactionId, String personId, Boolean repayment) {
		RepaymentDecideRequestDto r = new RepaymentDecideRequestDto();
		r.setTransactionId(transactionId);
		r.setPersonId(personId);
		r.setRepayment(repayment);
		return r;
	}

	private static AliasLinkRequestDto link(List<String> aliases) {
		AliasLinkRequestDto r = new AliasLinkRequestDto();
		r.setTransactionId(ID);
		r.setPersonId(ID);
		r.setAliases(aliases);
		return r;
	}

	private static void invalid(Runnable call) {
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, call::run).getMessage());
	}

	@Test
	void anAnswerNeedsTwoIdsAndYesOrNo() {
		assertDoesNotThrow(() -> PeopleValidator.validateRepayment(decision(ID, ID, true)));
		assertDoesNotThrow(() -> PeopleValidator.validateRepayment(decision(ID, ID, false)));
		invalid(() -> PeopleValidator.validateRepayment(null));
		invalid(() -> PeopleValidator.validateRepayment(decision(ID, ID, null)));
		invalid(() -> PeopleValidator.validateRepayment(decision("x", ID, true)));
		invalid(() -> PeopleValidator.validateRepayment(decision(ID, null, true)));
		invalid(() -> PeopleValidator.validateRepayment(decision(ID.replace('2', 'z'), ID, true)));
	}

	@Test
	void linkingNeedsOneToThreeShortAliases() {
		assertDoesNotThrow(() -> PeopleValidator.validateAliasLink(link(List.of("Sam Kumar", "sam@okaxis"))));
		invalid(() -> PeopleValidator.validateAliasLink(null));
		invalid(() -> PeopleValidator.validateAliasLink(link(List.of())));
		invalid(() -> PeopleValidator.validateAliasLink(link(List.of("a", "b", "c", "d"))));
		invalid(() -> PeopleValidator.validateAliasLink(link(List.of(" "))));
		invalid(() -> PeopleValidator.validateAliasLink(link(List.of("x".repeat(61)))));
		invalid(() -> PeopleValidator.validateAliasLink(link(null)));
	}

	@Test
	void anIdMustBeIdShaped() {
		assertDoesNotThrow(() -> PeopleValidator.validateId(ID));
		invalid(() -> PeopleValidator.validateId(null));
		invalid(() -> PeopleValidator.validateId("1; drop table"));
	}
}
