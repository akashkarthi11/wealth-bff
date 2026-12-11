package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.ConnectionDto;
import com.wealth.common.model.dto.admin.ConnectionRequestDto;
import com.wealth.common.model.dto.admin.KafkaClusterRequestDto;
import com.wealth.common.model.dto.admin.KafkaClustersDto;
import com.wealth.common.model.dto.admin.KafkaPurposeRequestDto;
import com.wealth.common.model.dto.admin.DatabaseCopyJobSettingsDto;
import com.wealth.common.model.dto.admin.DiscoveryJobSettingsDto;
import com.wealth.common.model.dto.admin.EvidenceJobSettingsDto;
import com.wealth.common.model.dto.admin.AllJobsSwitchDto;
import com.wealth.common.model.dto.admin.InterestJobSettingsDto;
import com.wealth.common.model.dto.admin.ResearchJobSettingsDto;
import com.wealth.common.model.dto.admin.GmailJobSettingsDto;
import com.wealth.common.model.dto.admin.JobSettingsDto;

// Environment settings (Redis and Kafka addresses). Admin only, decided in the BSS, which owns both.
@RequestMapping(WealthConstants.ENVIRONMENT_BASE)
public interface IfEnvironmentContract {

	@PostMapping(WealthConstants.ENV_REDIS_GET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> redisGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_REDIS_UPDATE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> redisUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody ConnectionRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_REDIS_RESET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> redisReset(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	// The Active / Inactive switch for Redis and Kafka (request.enabled). Decided in the BSS.
	@PostMapping(WealthConstants.ENV_REDIS_ACTIVE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> redisActive(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody ConnectionRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_KAFKA_ACTIVE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> kafkaActive(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody ConnectionRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_KAFKA_REFRESH)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> kafkaRefreshTime(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody ConnectionRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_KAFKA_GET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> kafkaGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_KAFKA_UPDATE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> kafkaUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody ConnectionRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_KAFKA_RESET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> kafkaReset(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	// The extra Kafka clusters and the purpose table. Admin only, decided in the BSS.
	@PostMapping(WealthConstants.ENV_KAFKA_CLUSTERS_GET)
	ResponseEntity<ApiResponse<KafkaClustersDto, Void>> kafkaClustersGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_KAFKA_CLUSTER_SAVE)
	ResponseEntity<ApiResponse<KafkaClustersDto, Void>> kafkaClusterSave(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody KafkaClusterRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_KAFKA_CLUSTER_DELETE)
	ResponseEntity<ApiResponse<KafkaClustersDto, Void>> kafkaClusterDelete(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody KafkaClusterRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_KAFKA_PURPOSE_SET)
	ResponseEntity<ApiResponse<KafkaClustersDto, Void>> kafkaPurposeSet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody KafkaPurposeRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_POSTGRES_GET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> postgresGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_POSTGRES_STANDBY_GET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> postgresStandbyGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_POSTGRES_ACTIVE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> postgresActive(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody ConnectionRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_POSTGRES_STANDBY_ACTIVE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> postgresStandbyActive(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody ConnectionRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_POSTGRES_UPDATE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> postgresUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody ConnectionRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_POSTGRES_RESET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> postgresReset(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	// Admin: saves an address in the table (the UI uses this for its own address). Decided in the BSS.
	@PostMapping(WealthConstants.ENV_ADDRESS_SAVE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> addressSave(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody ConnectionRequestDto request) throws KarthiException;

	// Admin: the Angel One fetch job settings (on or off, intervals, holiday guard). Decided and kept in the BSS.
	@PostMapping(WealthConstants.ENV_JOBS_GET)
	ResponseEntity<ApiResponse<JobSettingsDto, Void>> jobsGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_JOBS_UPDATE)
	ResponseEntity<ApiResponse<JobSettingsDto, Void>> jobsUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody JobSettingsDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_JOBS_RESET)
	ResponseEntity<ApiResponse<JobSettingsDto, Void>> jobsReset(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	// Admin: the daily stock evidence job settings (on or off and the start time, IST). Decided and kept in the BSS; the answer also shows how the last run ended.
	@PostMapping(WealthConstants.ENV_EVIDENCE_JOBS_GET)
	ResponseEntity<ApiResponse<EvidenceJobSettingsDto, Void>> evidenceJobGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_EVIDENCE_JOBS_UPDATE)
	ResponseEntity<ApiResponse<EvidenceJobSettingsDto, Void>> evidenceJobUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody EvidenceJobSettingsDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_EVIDENCE_JOBS_RESET)
	ResponseEntity<ApiResponse<EvidenceJobSettingsDto, Void>> evidenceJobReset(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	// Admin: the overall jobs switch. Off: no job starts anything; each job keeps its own switch.
	@PostMapping(WealthConstants.ENV_ALL_JOBS_GET)
	ResponseEntity<ApiResponse<AllJobsSwitchDto, Void>> allJobsGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.ENV_ALL_JOBS_UPDATE)
	ResponseEntity<ApiResponse<AllJobsSwitchDto, Void>> allJobsUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody AllJobsSwitchDto request)
			throws KarthiException;

	// Admin: the nightly interest job settings (on or off and the start time, IST). Decided and kept in the BSS; the answer also shows how the last run ended.
	@PostMapping(WealthConstants.ENV_INTEREST_JOBS_GET)
	ResponseEntity<ApiResponse<InterestJobSettingsDto, Void>> interestJobGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_INTEREST_JOBS_UPDATE)
	ResponseEntity<ApiResponse<InterestJobSettingsDto, Void>> interestJobUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody InterestJobSettingsDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_INTEREST_JOBS_RESET)
	ResponseEntity<ApiResponse<InterestJobSettingsDto, Void>> interestJobReset(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	// Admin: the news research job settings (on or off and how often, in hours). Decided and kept in the BSS; the answer also shows how the last run ended.
	@PostMapping(WealthConstants.ENV_RESEARCH_JOBS_GET)
	ResponseEntity<ApiResponse<ResearchJobSettingsDto, Void>> researchJobGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_RESEARCH_JOBS_UPDATE)
	ResponseEntity<ApiResponse<ResearchJobSettingsDto, Void>> researchJobUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody ResearchJobSettingsDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_RESEARCH_JOBS_RESET)
	ResponseEntity<ApiResponse<ResearchJobSettingsDto, Void>> researchJobReset(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	// Admin: AI Discover's daily debate cap. Decided and kept in the BSS.
	@PostMapping(WealthConstants.ENV_DISCOVERY_JOBS_GET)
	ResponseEntity<ApiResponse<DiscoveryJobSettingsDto, Void>> discoveryJobGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_DISCOVERY_JOBS_UPDATE)
	ResponseEntity<ApiResponse<DiscoveryJobSettingsDto, Void>> discoveryJobUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody DiscoveryJobSettingsDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_DISCOVERY_JOBS_RESET)
	ResponseEntity<ApiResponse<DiscoveryJobSettingsDto, Void>> discoveryJobReset(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	// Admin: the standby database copy job cron (six-field); blank means the BFF env cron. Decided and kept in the BSS.
	@PostMapping(WealthConstants.ENV_DATABASE_COPY_JOBS_GET)
	ResponseEntity<ApiResponse<DatabaseCopyJobSettingsDto, Void>> databaseCopyJobGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_DATABASE_COPY_JOBS_UPDATE)
	ResponseEntity<ApiResponse<DatabaseCopyJobSettingsDto, Void>> databaseCopyJobUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody DatabaseCopyJobSettingsDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_DATABASE_COPY_JOBS_RESET)
	ResponseEntity<ApiResponse<DatabaseCopyJobSettingsDto, Void>> databaseCopyJobReset(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	// Admin: the Gmail timed read settings (on or off, default and allowed intervals). Decided and kept in the BSS.
	@PostMapping(WealthConstants.ENV_GMAIL_JOBS_GET)
	ResponseEntity<ApiResponse<GmailJobSettingsDto, Void>> gmailJobsGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_GMAIL_JOBS_UPDATE)
	ResponseEntity<ApiResponse<GmailJobSettingsDto, Void>> gmailJobsUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody GmailJobSettingsDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_GMAIL_JOBS_RESET)
	ResponseEntity<ApiResponse<GmailJobSettingsDto, Void>> gmailJobsReset(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	// Admin: the sign-up access code. get shows the state only (never the code); update saves a new code; close stops sign-up; reset goes back to the deployed key.
	@PostMapping(WealthConstants.ENV_SIGNUP_GET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> signupGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_SIGNUP_UPDATE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> signupUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody ConnectionRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ENV_SIGNUP_CLOSE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> signupClose(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.ENV_SIGNUP_RESET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> signupReset(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;
}
