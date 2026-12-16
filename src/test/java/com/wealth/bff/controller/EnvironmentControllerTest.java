package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.ConnectionDto;
import com.wealth.common.model.dto.admin.ConnectionRequestDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class EnvironmentControllerTest {

	private WealthFeignClient feign;
	private EnvironmentController controller;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		controller = new EnvironmentController(feign);
		RequestHeaderUtil.setIp("203.0.113.5");
	}

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	private ConnectionRequestDto request(String address) {
		ConnectionRequestDto r = new ConnectionRequestDto();
		r.setUrl(address);
		return r;
	}

	private com.wealth.common.model.dto.admin.JobSettingsDto jobs(java.util.List<Integer> minutes) {
		com.wealth.common.model.dto.admin.JobSettingsDto r = new com.wealth.common.model.dto.admin.JobSettingsDto();
		r.setEnabled(true);
		r.setDefaultMinutes(10);
		r.setMinutes(minutes);
		r.setHolidayRuns(3);
		r.setHolidayMinutes(30);
		return r;
	}

	@Test
	void theJobSettingsAreForwardedWithTheTokenAndAnUnusableBodyIsRefusedAtTheEdge() {
		ApiResponse<com.wealth.common.model.dto.admin.JobSettingsDto, Void> body = new ApiResponse<>();
		com.wealth.common.model.dto.admin.JobSettingsDto ok = jobs(java.util.List.of(5, 10));
		when(feign.environmentJobsGet("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentJobsUpdate("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentJobsReset("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.status(HttpStatus.ACCEPTED).body(body));

		assertEquals(body, controller.jobsGet("Bearer t").getBody());
		assertEquals(body, controller.jobsUpdate("Bearer t", ok).getBody());
		assertEquals(HttpStatus.ACCEPTED, controller.jobsReset("Bearer t").getStatusCode());

		for (com.wealth.common.model.dto.admin.JobSettingsDto bad : java.util.Arrays.asList(null, jobs(null), jobs(java.util.List.of()), jobs(java.util.Arrays.asList(5, null)),
				jobs(java.util.List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11)))) {
			assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> controller.jobsUpdate("Bearer t", bad)).getMessage());
		}
		verify(feign, times(1)).environmentJobsUpdate(any(), any(), any());
	}

	private com.wealth.common.model.dto.admin.GmailJobSettingsDto gmailJobs(java.util.List<Integer> minutes) {
		com.wealth.common.model.dto.admin.GmailJobSettingsDto r = new com.wealth.common.model.dto.admin.GmailJobSettingsDto();
		r.setEnabled(true);
		r.setDefaultMinutes(15);
		r.setMinutes(minutes);
		return r;
	}

	@Test
	void theGmailJobSettingsAreForwardedWithTheTokenAndAnUnusableBodyIsRefusedAtTheEdge() {
		ApiResponse<com.wealth.common.model.dto.admin.GmailJobSettingsDto, Void> body = new ApiResponse<>();
		com.wealth.common.model.dto.admin.GmailJobSettingsDto ok = gmailJobs(java.util.List.of(15, 30));
		when(feign.environmentGmailJobsGet("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentGmailJobsUpdate("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentGmailJobsReset("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.status(HttpStatus.ACCEPTED).body(body));

		assertEquals(body, controller.gmailJobsGet("Bearer t").getBody());
		assertEquals(body, controller.gmailJobsUpdate("Bearer t", ok).getBody());
		assertEquals(HttpStatus.ACCEPTED, controller.gmailJobsReset("Bearer t").getStatusCode());

		com.wealth.common.model.dto.admin.GmailJobSettingsDto emptyStatements = gmailJobs(java.util.List.of(15));
		emptyStatements.setStatementMinutes(java.util.List.of());
		com.wealth.common.model.dto.admin.GmailJobSettingsDto nullStatement = gmailJobs(java.util.List.of(15));
		nullStatement.setStatementMinutes(java.util.Arrays.asList(5, null));
		com.wealth.common.model.dto.admin.GmailJobSettingsDto goodStatements = gmailJobs(java.util.List.of(15));
		goodStatements.setStatementMinutes(java.util.List.of(30, 60));
		when(feign.environmentGmailJobsUpdate("Bearer t", "203.0.113.5", goodStatements)).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.gmailJobsUpdate("Bearer t", goodStatements).getBody());

		for (com.wealth.common.model.dto.admin.GmailJobSettingsDto bad : java.util.Arrays.asList(null, gmailJobs(null), gmailJobs(java.util.List.of()), gmailJobs(java.util.Arrays.asList(5, null)), emptyStatements, nullStatement,
				gmailJobs(java.util.List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11)))) {
			assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> controller.gmailJobsUpdate("Bearer t", bad)).getMessage());
		}
		verify(feign, times(2)).environmentGmailJobsUpdate(any(), any(), any());
	}

	@Test
	void theEvidenceJobSettingsAreForwardedWithTheTokenAndAMissingBodyIsRefusedAtTheEdge() {
		ApiResponse<com.wealth.common.model.dto.admin.EvidenceJobSettingsDto, Void> body = new ApiResponse<>();
		com.wealth.common.model.dto.admin.EvidenceJobSettingsDto ok = new com.wealth.common.model.dto.admin.EvidenceJobSettingsDto();
		ok.setEnabled(true);
		ok.setRunHour(17);
		when(feign.environmentEvidenceJobGet("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentEvidenceJobUpdate("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentEvidenceJobReset("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.status(HttpStatus.ACCEPTED).body(body));

		assertEquals(body, controller.evidenceJobGet("Bearer t").getBody());
		assertEquals(body, controller.evidenceJobUpdate("Bearer t", ok).getBody());
		assertEquals(HttpStatus.ACCEPTED, controller.evidenceJobReset("Bearer t").getStatusCode());

		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> controller.evidenceJobUpdate("Bearer t", null)).getMessage());
		verify(feign, times(1)).environmentEvidenceJobUpdate(any(), any(), any());
	}

	@Test
	void theOverallJobsSwitchIsForwardedWithTheTokenAndAMissingBodyIsRefusedAtTheEdge() {
		ApiResponse<com.wealth.common.model.dto.admin.AllJobsSwitchDto, Void> body = new ApiResponse<>();
		com.wealth.common.model.dto.admin.AllJobsSwitchDto off = new com.wealth.common.model.dto.admin.AllJobsSwitchDto();
		when(feign.environmentAllJobsGet("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentAllJobsUpdate("Bearer t", "203.0.113.5", off)).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, controller.allJobsGet("Bearer t").getBody());
		assertEquals(body, controller.allJobsUpdate("Bearer t", off).getBody());

		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> controller.allJobsUpdate("Bearer t", null)).getMessage());
		verify(feign, times(1)).environmentAllJobsUpdate(any(), any(), any());
	}

	@Test
	void theInterestJobSettingsAreForwardedWithTheTokenAndAMissingBodyIsRefusedAtTheEdge() {
		ApiResponse<com.wealth.common.model.dto.admin.InterestJobSettingsDto, Void> body = new ApiResponse<>();
		com.wealth.common.model.dto.admin.InterestJobSettingsDto ok = new com.wealth.common.model.dto.admin.InterestJobSettingsDto();
		ok.setEnabled(true);
		ok.setRunHour(2);
		when(feign.environmentInterestJobGet("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentInterestJobUpdate("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentInterestJobReset("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.status(HttpStatus.ACCEPTED).body(body));

		assertEquals(body, controller.interestJobGet("Bearer t").getBody());
		assertEquals(body, controller.interestJobUpdate("Bearer t", ok).getBody());
		assertEquals(HttpStatus.ACCEPTED, controller.interestJobReset("Bearer t").getStatusCode());

		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> controller.interestJobUpdate("Bearer t", null)).getMessage());
		verify(feign, times(1)).environmentInterestJobUpdate(any(), any(), any());
	}


	@Test
	void theNewsResearchJobSettingsAreForwardedWithTheTokenAndAMissingBodyIsRefusedAtTheEdge() {
		ApiResponse<com.wealth.common.model.dto.admin.ResearchJobSettingsDto, Void> body = new ApiResponse<>();
		com.wealth.common.model.dto.admin.ResearchJobSettingsDto ok = new com.wealth.common.model.dto.admin.ResearchJobSettingsDto();
		ok.setEnabled(true);
		ok.setIntervalHours(3);
		when(feign.environmentResearchJobGet("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentResearchJobUpdate("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentResearchJobReset("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.status(HttpStatus.ACCEPTED).body(body));

		assertEquals(body, controller.researchJobGet("Bearer t").getBody());
		assertEquals(body, controller.researchJobUpdate("Bearer t", ok).getBody());
		assertEquals(HttpStatus.ACCEPTED, controller.researchJobReset("Bearer t").getStatusCode());

		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> controller.researchJobUpdate("Bearer t", null)).getMessage());
		verify(feign, times(1)).environmentResearchJobUpdate(any(), any(), any());
	}

	@Test
	void theKafkaClustersCallsAreForwardedAndABadBodyIsRefusedAtTheEdge() {
		ApiResponse<com.wealth.common.model.dto.admin.KafkaClustersDto, Void> body = new ApiResponse<>();
		com.wealth.common.model.dto.admin.KafkaClusterRequestDto ok = new com.wealth.common.model.dto.admin.KafkaClusterRequestDto();
		ok.setName("ntail");
		ok.setServers("host:9092");
		ok.setMechanism("PLAIN");
		com.wealth.common.model.dto.admin.KafkaPurposeRequestDto purpose = new com.wealth.common.model.dto.admin.KafkaPurposeRequestDto();
		purpose.setPurpose("money-events");
		purpose.setCluster("ntail");
		when(feign.environmentKafkaClustersGet("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentKafkaClusterSave("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentKafkaClusterDelete("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentKafkaPurposeSet("Bearer t", "203.0.113.5", purpose)).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, controller.kafkaClustersGet("Bearer t").getBody());
		assertEquals(body, controller.kafkaClusterSave("Bearer t", ok).getBody());
		assertEquals(body, controller.kafkaClusterDelete("Bearer t", ok).getBody());
		assertEquals(body, controller.kafkaPurposeSet("Bearer t", purpose).getBody());

		com.wealth.common.model.dto.admin.KafkaClusterRequestDto noServers = new com.wealth.common.model.dto.admin.KafkaClusterRequestDto();
		noServers.setName("x");
		noServers.setMechanism("PLAIN");
		assertEquals(BaseError.KAFKA_CLUSTER_INVALID, assertThrows(KarthiException.class, () -> controller.kafkaClusterSave("Bearer t", noServers)).getMessage());
		assertEquals(BaseError.KAFKA_CLUSTER_INVALID, assertThrows(KarthiException.class, () -> controller.kafkaClusterDelete("Bearer t", null)).getMessage());
		assertEquals(BaseError.KAFKA_CLUSTER_INVALID, assertThrows(KarthiException.class, () -> controller.kafkaPurposeSet("Bearer t", new com.wealth.common.model.dto.admin.KafkaPurposeRequestDto())).getMessage());
		verify(feign, times(1)).environmentKafkaClusterSave(any(), any(), any());
	}

	@Test
	void readsAndResetsForwardTheTokenAndTheCallerIp() {
		ApiResponse<ConnectionDto, Void> body = new ApiResponse<>();
		when(feign.environmentRedisGet("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentKafkaReset("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.status(HttpStatus.ACCEPTED).body(body));

		assertEquals(body, controller.redisGet("Bearer t").getBody());
		assertEquals(HttpStatus.ACCEPTED, controller.kafkaReset("Bearer t").getStatusCode());
	}

	@Test
	void aServiceAddressIsCheckedAtTheEdgeThenForwarded() {
		ConnectionRequestDto ok = request("http://172.27.99.226:8080");
		ok.setKey("ui_to_bff");
		ApiResponse<ConnectionDto, Void> body = new ApiResponse<>();
		when(feign.environmentAddressSave("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));
		assertEquals(body, controller.addressSave("Bearer t", ok).getBody());

		for (String badUrl : new String[] { "redis.example.com:6379", "ftp://x", "http://x/path", "http://x;drop", "" }) {
			ConnectionRequestDto bad = request(badUrl);
			bad.setKey("bff_to_bss");
			assertEquals(BaseError.CONNECTION_ADDRESS_INVALID, assertThrows(KarthiException.class, () -> controller.addressSave("Bearer t", bad)).getMessage(), badUrl);
		}
		ConnectionRequestDto wrongKey = request("http://x:1");
		wrongKey.setKey("redis");
		assertThrows(KarthiException.class, () -> controller.addressSave("Bearer t", wrongKey));
	}

	@Test
	void theActiveSwitchNeedsTrueOrFalseThenIsForwarded() {
		ConnectionRequestDto off = new ConnectionRequestDto();
		off.setEnabled(false);
		ApiResponse<ConnectionDto, Void> body = new ApiResponse<>();
		when(feign.environmentRedisActive("Bearer t", "203.0.113.5", off)).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentKafkaActive("Bearer t", "203.0.113.5", off)).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, controller.redisActive("Bearer t", off).getBody());
		assertEquals(body, controller.kafkaActive("Bearer t", off).getBody());

		assertEquals(BaseError.PROVIDER_INVALID, assertThrows(KarthiException.class, () -> controller.redisActive("Bearer t", new ConnectionRequestDto())).getMessage());
		assertThrows(KarthiException.class, () -> controller.kafkaActive("Bearer t", null));
		verify(feign, never()).environmentRedisActive(any(), any(), org.mockito.ArgumentMatchers.argThat(r -> r != null && r.getEnabled() == null));
	}

	@Test
	void theRefreshTimeNeedsANumberAtTheEdgeAndIsThenForwarded() {
		ConnectionRequestDto ok = new ConnectionRequestDto();
		ok.setRefreshSeconds(15);
		ApiResponse<ConnectionDto, Void> body = new ApiResponse<>();
		when(feign.environmentKafkaRefreshTime("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, controller.kafkaRefreshTime("Bearer t", ok).getBody());
		assertEquals(BaseError.REFRESH_TIME_INVALID, assertThrows(KarthiException.class, () -> controller.kafkaRefreshTime("Bearer t", new ConnectionRequestDto())).getMessage());
		assertThrows(KarthiException.class, () -> controller.kafkaRefreshTime("Bearer t", null));
	}

	@Test
	void anUpdateIsCheckedAtTheEdgeThenForwarded() {
		ConnectionRequestDto ok = request("redis.example.com:6379");
		ApiResponse<ConnectionDto, Void> body = new ApiResponse<>();
		when(feign.environmentRedisUpdate("Bearer t", "203.0.113.5", ok)).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, controller.redisUpdate("Bearer t", ok).getBody());
		assertEquals(BaseError.ENVIRONMENT_ADDRESS_INVALID, assertThrows(KarthiException.class, () -> controller.redisUpdate("Bearer t", request("a;b"))).getMessage());
		assertThrows(KarthiException.class, () -> controller.kafkaUpdate("Bearer t", request(" ")));
		assertThrows(KarthiException.class, () -> controller.kafkaUpdate("Bearer t", null));

		ConnectionRequestDto longPassword = request("db.example.com:5432");
		longPassword.setPassword("x".repeat(201));
		assertEquals(BaseError.ENVIRONMENT_CREDENTIALS_INVALID, assertThrows(KarthiException.class, () -> controller.postgresUpdate("Bearer t", longPassword)).getMessage());
		verify(feign, never()).environmentPostgresUpdate(any(), any(), any());

		ConnectionRequestDto login = request("db.example.com:5432");
		login.setUsername("bob");
		login.setPassword("pw");
		ApiResponse<ConnectionDto, Void> saved = new ApiResponse<>();
		when(feign.environmentPostgresUpdate("Bearer t", "203.0.113.5", login)).thenReturn(ResponseEntity.ok(saved));
		assertEquals(saved, controller.postgresUpdate("Bearer t", login).getBody());
		verify(feign, never()).environmentKafkaUpdate(any(), any(), any());
	}

	@Test
	void theSignupCodeIsForwardedOnlyWhenPresentAndNotTooLong() {
		ApiResponse<ConnectionDto, Void> body = new ApiResponse<>();
		ConnectionRequestDto good = new ConnectionRequestDto();
		good.setPassword("a-long-enough-code");
		when(feign.environmentSignupUpdate("Bearer t", "203.0.113.5", good)).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentSignupGet("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentSignupClose("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.environmentSignupReset("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, controller.signupUpdate("Bearer t", good).getBody());
		assertEquals(body, controller.signupGet("Bearer t").getBody());
		assertEquals(body, controller.signupClose("Bearer t").getBody());
		assertEquals(body, controller.signupReset("Bearer t").getBody());

		for (String bad : new String[] { null, "", "x".repeat(201) }) {
			ConnectionRequestDto request = new ConnectionRequestDto();
			request.setPassword(bad);
			assertEquals(BaseError.ENVIRONMENT_CREDENTIALS_INVALID, assertThrows(KarthiException.class, () -> controller.signupUpdate("Bearer t", request)).getMessage());
		}
		verify(feign, times(1)).environmentSignupUpdate(any(), any(), any());
	}
}
