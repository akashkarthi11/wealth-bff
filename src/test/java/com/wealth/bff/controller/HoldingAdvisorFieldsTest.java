package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wealth.common.model.dto.invest.HoldingDto;

// The BSS answer is passed on as the common DTOs: the Stock Advisor decision of a holding must survive the JSON pass-through, or the icon on the Investments screen would never show.
class HoldingAdvisorFieldsTest {

	@Test
	void theAdvisorDecisionAndItsTimeSurviveTheJsonPassThrough() throws Exception {
		HoldingDto holding = new ObjectMapper().readValue("{\"symbol\":\"BEL\",\"advisorDecision\":\"HOLD\",\"advisorAt\":\"2026-11-30T14:52:31.000+00:00\"}", HoldingDto.class);

		assertEquals("HOLD", holding.getAdvisorDecision());
		assertEquals(Instant.parse("2026-11-30T14:52:31Z"), holding.getAdvisorAt().toInstant());
	}

	@Test
	void aHoldingWithoutADecisionHasNone() throws Exception {
		HoldingDto holding = new ObjectMapper().readValue("{\"symbol\":\"HAL\"}", HoldingDto.class);

		assertNull(holding.getAdvisorDecision());
		assertNull(holding.getAdvisorAt());
	}
}
