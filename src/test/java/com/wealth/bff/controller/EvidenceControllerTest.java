package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.model.dto.advisor.EvidenceDto;
import com.wealth.common.model.dto.advisor.EvidenceRunDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class EvidenceControllerTest {

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	@Test
	void everyCallIsForwardedWithTheTokenAndTheCallerIp() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<EvidenceRunDto, Void> run = new ApiResponse<>();
		ApiResponse<EvidenceDto, Void> list = new ApiResponse<>();
		when(feign.evidenceCollect("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(run));
		when(feign.evidenceStatus("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(run));
		when(feign.evidenceList("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(list));
		EvidenceController controller = new EvidenceController(feign);

		assertEquals(run, controller.collect("Bearer t").getBody());
		assertEquals(run, controller.status("Bearer t").getBody());
		assertEquals(list, controller.list("Bearer t").getBody());
		verify(feign).evidenceCollect("Bearer t", "203.0.113.5");
	}

	// The BSS answer is passed on as the common DTOs: the announcement counts must survive a JSON round trip.
	@Test
	void theAnnouncementFiguresSurviveTheJsonPassThrough() throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		EvidenceRunDto run = mapper.readValue("{\"running\":false,\"stocks\":2,\"announcements\":14,\"announcementsFailed\":1,\"note\":\"n\"}", EvidenceRunDto.class);
		assertEquals(14, run.getAnnouncements());
		assertEquals(1, run.getAnnouncementsFailed());
		com.wealth.common.model.dto.advisor.EvidenceStatementDto row = mapper.readValue(
				"{\"symbol\":\"HAL\",\"status\":\"stored\",\"announcements\":12,\"newestAnnouncementAt\":\"2026-11-30T10:08:00.000+00:00\",\"newestAnnouncementCategory\":\"Dividend\"}",
				com.wealth.common.model.dto.advisor.EvidenceStatementDto.class);
		assertEquals(12, row.getAnnouncements());
		assertEquals("Dividend", row.getNewestAnnouncementCategory());
		assertEquals(java.time.Instant.parse("2026-11-30T10:08:00Z"), row.getNewestAnnouncementAt().toInstant());
		com.wealth.common.model.dto.advisor.EvidenceStatementDto tech = mapper.readValue("{\"symbol\":\"HAL\",\"rsi14\":58.12,\"sma50\":441.2,\"macd\":1.2345,\"technicalAsOf\":\"2026-11-27T10:00:00.000+00:00\"}", com.wealth.common.model.dto.advisor.EvidenceStatementDto.class);
		assertEquals(new java.math.BigDecimal("58.12"), tech.getRsi14());
		assertEquals(new java.math.BigDecimal("1.2345"), tech.getMacd());
		assertNull(tech.getSma200());
		assertEquals(java.time.Instant.parse("2026-11-27T10:00:00Z"), tech.getTechnicalAsOf().toInstant());
		com.wealth.common.model.dto.advisor.EvidenceStatementDto gate = mapper.readValue("{\"symbol\":\"HAL\",\"gate\":\"DATA_REQUIRED\",\"missing\":\"financial_statement, technical_indicator\"}", com.wealth.common.model.dto.advisor.EvidenceStatementDto.class);
		assertEquals("DATA_REQUIRED", gate.getGate());
		assertEquals("financial_statement, technical_indicator", gate.getMissing());
		assertEquals(3, mapper.readValue("{\"technicals\":3,\"technicalsSkipped\":1}", EvidenceRunDto.class).getTechnicals());
		assertNull(mapper.readValue("{\"symbol\":\"BEL\"}", com.wealth.common.model.dto.advisor.EvidenceStatementDto.class).getNewestAnnouncementAt());
	}
}
