package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfEnvironmentContract;
import com.wealth.bff.validator.EnvironmentValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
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
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class EnvironmentController extends WealthBaseController implements IfEnvironmentContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(EnvironmentController.class);

	private final WealthFeignClient feignClient;

	public EnvironmentController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<EvidenceJobSettingsDto, Void>> evidenceJobGet(String authorization) throws KarthiException {
		LOGGER.info("Entering evidenceJobGet BFF");
		return handleResponse(feignClient.environmentEvidenceJobGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<EvidenceJobSettingsDto, Void>> evidenceJobUpdate(String authorization, EvidenceJobSettingsDto request) throws KarthiException {
		LOGGER.info("Entering evidenceJobUpdate BFF");
		EnvironmentValidator.validateEvidenceJob(request);
		return handleResponse(feignClient.environmentEvidenceJobUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<EvidenceJobSettingsDto, Void>> evidenceJobReset(String authorization) throws KarthiException {
		LOGGER.info("Entering evidenceJobReset BFF");
		return handleResponse(feignClient.environmentEvidenceJobReset(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<AllJobsSwitchDto, Void>> allJobsGet(String authorization) throws KarthiException {
		LOGGER.info("Entering allJobsGet BFF");
		return handleResponse(feignClient.environmentAllJobsGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<AllJobsSwitchDto, Void>> allJobsUpdate(String authorization, AllJobsSwitchDto request) throws KarthiException {
		LOGGER.info("Entering allJobsUpdate BFF");
		EnvironmentValidator.validateAllJobs(request);
		return handleResponse(feignClient.environmentAllJobsUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<InterestJobSettingsDto, Void>> interestJobGet(String authorization) throws KarthiException {
		LOGGER.info("Entering interestJobGet BFF");
		return handleResponse(feignClient.environmentInterestJobGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<InterestJobSettingsDto, Void>> interestJobUpdate(String authorization, InterestJobSettingsDto request) throws KarthiException {
		LOGGER.info("Entering interestJobUpdate BFF");
		EnvironmentValidator.validateInterestJob(request);
		return handleResponse(feignClient.environmentInterestJobUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<InterestJobSettingsDto, Void>> interestJobReset(String authorization) throws KarthiException {
		LOGGER.info("Entering interestJobReset BFF");
		return handleResponse(feignClient.environmentInterestJobReset(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<ResearchJobSettingsDto, Void>> researchJobGet(String authorization) throws KarthiException {
		LOGGER.info("Entering researchJobGet BFF");
		return handleResponse(feignClient.environmentResearchJobGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<ResearchJobSettingsDto, Void>> researchJobUpdate(String authorization, ResearchJobSettingsDto request) throws KarthiException {
		LOGGER.info("Entering researchJobUpdate BFF");
		EnvironmentValidator.validateResearchJob(request);
		return handleResponse(feignClient.environmentResearchJobUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<ResearchJobSettingsDto, Void>> researchJobReset(String authorization) throws KarthiException {
		LOGGER.info("Entering researchJobReset BFF");
		return handleResponse(feignClient.environmentResearchJobReset(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<DiscoveryJobSettingsDto, Void>> discoveryJobGet(String authorization) throws KarthiException {
		LOGGER.info("Entering discoveryJobGet BFF");
		return handleResponse(feignClient.environmentDiscoveryJobGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<DiscoveryJobSettingsDto, Void>> discoveryJobUpdate(String authorization, DiscoveryJobSettingsDto request) throws KarthiException {
		LOGGER.info("Entering discoveryJobUpdate BFF");
		EnvironmentValidator.validateDiscoveryJob(request);
		return handleResponse(feignClient.environmentDiscoveryJobUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<DiscoveryJobSettingsDto, Void>> discoveryJobReset(String authorization) throws KarthiException {
		LOGGER.info("Entering discoveryJobReset BFF");
		return handleResponse(feignClient.environmentDiscoveryJobReset(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<DatabaseCopyJobSettingsDto, Void>> databaseCopyJobGet(String authorization) throws KarthiException {
		LOGGER.info("Entering databaseCopyJobGet BFF");
		return handleResponse(feignClient.environmentDatabaseCopyJobGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<DatabaseCopyJobSettingsDto, Void>> databaseCopyJobUpdate(String authorization, DatabaseCopyJobSettingsDto request) throws KarthiException {
		LOGGER.info("Entering databaseCopyJobUpdate BFF");
		EnvironmentValidator.validateDatabaseCopyJob(request);
		return handleResponse(feignClient.environmentDatabaseCopyJobUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<DatabaseCopyJobSettingsDto, Void>> databaseCopyJobReset(String authorization) throws KarthiException {
		LOGGER.info("Entering databaseCopyJobReset BFF");
		return handleResponse(feignClient.environmentDatabaseCopyJobReset(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<GmailJobSettingsDto, Void>> gmailJobsGet(String authorization) throws KarthiException {
		LOGGER.info("Entering gmailJobsGet BFF");
		return handleResponse(feignClient.environmentGmailJobsGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<GmailJobSettingsDto, Void>> gmailJobsUpdate(String authorization, GmailJobSettingsDto request) throws KarthiException {
		LOGGER.info("Entering gmailJobsUpdate BFF");
		EnvironmentValidator.validateGmailJobs(request);
		return handleResponse(feignClient.environmentGmailJobsUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<GmailJobSettingsDto, Void>> gmailJobsReset(String authorization) throws KarthiException {
		LOGGER.info("Entering gmailJobsReset BFF");
		return handleResponse(feignClient.environmentGmailJobsReset(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<JobSettingsDto, Void>> jobsGet(String authorization) throws KarthiException {
		LOGGER.info("Entering jobsGet BFF");
		return handleResponse(feignClient.environmentJobsGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<JobSettingsDto, Void>> jobsUpdate(String authorization, JobSettingsDto request) throws KarthiException {
		LOGGER.info("Entering jobsUpdate BFF");
		EnvironmentValidator.validateJobs(request);
		return handleResponse(feignClient.environmentJobsUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<JobSettingsDto, Void>> jobsReset(String authorization) throws KarthiException {
		LOGGER.info("Entering jobsReset BFF");
		return handleResponse(feignClient.environmentJobsReset(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> redisGet(String authorization) throws KarthiException {
		LOGGER.info("Entering redisGet BFF");
		return handleResponse(feignClient.environmentRedisGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> redisUpdate(String authorization, ConnectionRequestDto request) throws KarthiException {
		LOGGER.info("Entering redisUpdate BFF");
		EnvironmentValidator.validateAddress(request);
		return handleResponse(feignClient.environmentRedisUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> redisReset(String authorization) throws KarthiException {
		LOGGER.info("Entering redisReset BFF");
		return handleResponse(feignClient.environmentRedisReset(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> redisActive(String authorization, ConnectionRequestDto request) throws KarthiException {
		LOGGER.info("Entering redisActive BFF");
		EnvironmentValidator.validateActive(request);
		return handleResponse(feignClient.environmentRedisActive(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> kafkaActive(String authorization, ConnectionRequestDto request) throws KarthiException {
		LOGGER.info("Entering kafkaActive BFF");
		EnvironmentValidator.validateActive(request);
		return handleResponse(feignClient.environmentKafkaActive(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> kafkaRefreshTime(String authorization, ConnectionRequestDto request) throws KarthiException {
		LOGGER.info("Entering kafkaRefreshTime BFF");
		EnvironmentValidator.validateRefreshTime(request);
		return handleResponse(feignClient.environmentKafkaRefreshTime(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> kafkaGet(String authorization) throws KarthiException {
		LOGGER.info("Entering kafkaGet BFF");
		return handleResponse(feignClient.environmentKafkaGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> kafkaUpdate(String authorization, ConnectionRequestDto request) throws KarthiException {
		LOGGER.info("Entering kafkaUpdate BFF");
		EnvironmentValidator.validateAddress(request);
		return handleResponse(feignClient.environmentKafkaUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> kafkaReset(String authorization) throws KarthiException {
		LOGGER.info("Entering kafkaReset BFF");
		return handleResponse(feignClient.environmentKafkaReset(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<KafkaClustersDto, Void>> kafkaClustersGet(String authorization) throws KarthiException {
		LOGGER.info("Entering kafkaClustersGet BFF");
		return handleResponse(feignClient.environmentKafkaClustersGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<KafkaClustersDto, Void>> kafkaClusterSave(String authorization, KafkaClusterRequestDto request) throws KarthiException {
		LOGGER.info("Entering kafkaClusterSave BFF");
		EnvironmentValidator.validateKafkaCluster(request);
		return handleResponse(feignClient.environmentKafkaClusterSave(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<KafkaClustersDto, Void>> kafkaClusterDelete(String authorization, KafkaClusterRequestDto request) throws KarthiException {
		LOGGER.info("Entering kafkaClusterDelete BFF");
		EnvironmentValidator.validateKafkaClusterName(request);
		return handleResponse(feignClient.environmentKafkaClusterDelete(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<KafkaClustersDto, Void>> kafkaPurposeSet(String authorization, KafkaPurposeRequestDto request) throws KarthiException {
		LOGGER.info("Entering kafkaPurposeSet BFF");
		EnvironmentValidator.validateKafkaPurpose(request);
		return handleResponse(feignClient.environmentKafkaPurposeSet(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> postgresGet(String authorization) throws KarthiException {
		LOGGER.info("Entering postgresGet BFF");
		return handleResponse(feignClient.environmentPostgresGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> postgresStandbyGet(String authorization) throws KarthiException {
		LOGGER.info("Entering postgresStandbyGet BFF");
		return handleResponse(feignClient.environmentPostgresStandbyGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> postgresActive(String authorization, ConnectionRequestDto request) throws KarthiException {
		LOGGER.info("Entering postgresActive BFF");
		EnvironmentValidator.validateActive(request);
		return handleResponse(feignClient.environmentPostgresActive(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> postgresStandbyActive(String authorization, ConnectionRequestDto request) throws KarthiException {
		LOGGER.info("Entering postgresStandbyActive BFF");
		EnvironmentValidator.validateActive(request);
		return handleResponse(feignClient.environmentPostgresStandbyActive(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> postgresUpdate(String authorization, ConnectionRequestDto request) throws KarthiException {
		LOGGER.info("Entering postgresUpdate BFF");
		EnvironmentValidator.validateAddress(request);
		return handleResponse(feignClient.environmentPostgresUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> postgresReset(String authorization) throws KarthiException {
		LOGGER.info("Entering postgresReset BFF");
		return handleResponse(feignClient.environmentPostgresReset(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> addressSave(String authorization, ConnectionRequestDto request) throws KarthiException {
		LOGGER.info("Entering addressSave BFF");
		EnvironmentValidator.validateServiceAddress(request);
		return handleResponse(feignClient.environmentAddressSave(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> signupGet(String authorization) throws KarthiException {
		LOGGER.info("Entering signupGet BFF");
		return handleResponse(feignClient.environmentSignupGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> signupUpdate(String authorization, ConnectionRequestDto request) throws KarthiException {
		LOGGER.info("Entering signupUpdate BFF");
		EnvironmentValidator.validateAccessCode(request);
		return handleResponse(feignClient.environmentSignupUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> signupClose(String authorization) throws KarthiException {
		LOGGER.info("Entering signupClose BFF");
		return handleResponse(feignClient.environmentSignupClose(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<ConnectionDto, Void>> signupReset(String authorization) throws KarthiException {
		LOGGER.info("Entering signupReset BFF");
		return handleResponse(feignClient.environmentSignupReset(authorization, RequestHeaderUtil.getIp()));
	}
}
