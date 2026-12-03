package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.model.dto.advisor.AdvisorListDto;
import com.wealth.common.model.dto.advisor.AdvisorRequestDto;
import com.wealth.common.model.dto.advisor.AdvisorRunDto;
import com.wealth.common.model.dto.advisor.AdvisorScorecardDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class AdvisorControllerTest {

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	@Test
	void everyCallIsForwardedWithTheTokenTheCallerIpAndTheRequest() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<AdvisorListDto, Void> list = new ApiResponse<>();
		ApiResponse<AdvisorRunDto, Void> run = new ApiResponse<>();
		AdvisorRequestDto start = new AdvisorRequestDto();
		start.setSymbol("HAL");
		AdvisorRequestDto read = new AdvisorRequestDto();
		read.setRunId("22222222-2222-2222-2222-222222222222");
		when(feign.advisorList("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(list));
		when(feign.advisorRun("Bearer t", "203.0.113.5", start)).thenReturn(ResponseEntity.ok(run));
		when(feign.advisorDetail("Bearer t", "203.0.113.5", read)).thenReturn(ResponseEntity.ok(run));
		when(feign.advisorRunAll("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(list));
		AdvisorController controller = new AdvisorController(feign);

		assertEquals(list, controller.list("Bearer t").getBody());
		assertEquals(run, controller.run("Bearer t", start).getBody());
		assertEquals(run, controller.detail("Bearer t", read).getBody());
		assertEquals(list, controller.runAll("Bearer t").getBody());
		verify(feign).advisorRun("Bearer t", "203.0.113.5", start);

		ApiResponse<AdvisorScorecardDto, Void> scorecard = new ApiResponse<>();
		when(feign.advisorScorecard("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(scorecard));
		assertEquals(scorecard, controller.scorecard("Bearer t").getBody());

		ApiResponse<com.wealth.common.model.dto.advisor.DiscoverListDto, Void> discover = new ApiResponse<>();
		when(feign.advisorDiscover("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(discover));
		assertEquals(discover, controller.discover("Bearer t").getBody());
	}

	@Test
	void theAdvisorFiguresSurviveTheJsonPassThrough() throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		AdvisorRunDto run = mapper.readValue("{\"symbol\":\"HAL\",\"runId\":\"r\",\"status\":\"running\",\"step\":3,\"totalSteps\":9,\"running\":true,\"note\":null,"
				+ "\"messages\":[{\"sequenceNo\":0,\"speaker\":\"Bull Analyst\",\"text\":\"t\",\"position\":\"BUY\",\"createdAt\":\"2026-11-30T10:08:00.000+00:00\"}]}", AdvisorRunDto.class);
		assertEquals(3, run.getStep());
		assertEquals(true, run.isRunning());
		assertEquals("BUY", run.getMessages().get(0).getPosition());
		assertEquals(java.time.Instant.parse("2026-11-30T10:08:00Z"), run.getMessages().get(0).getCreatedAt().toInstant());
		AdvisorListDto list = mapper.readValue("{\"agentReady\":true,\"stocks\":[{\"symbol\":\"HAL\",\"decision\":\"HOLD\",\"step\":9}]}", AdvisorListDto.class);
		assertEquals(true, list.isAgentReady());
		assertEquals("HOLD", list.getStocks().get(0).getDecision());
	}
}
