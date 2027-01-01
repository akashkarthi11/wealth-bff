package com.wealth.bff.client;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.model.dto.AccountIdRequestDto;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.account.AccountCreateRequestDto;
import com.wealth.common.model.dto.account.BalanceRecordRequestDto;
import com.wealth.common.model.dto.account.BalanceRecordResultDto;
import com.wealth.common.model.dto.account.FdTermsRequestDto;
import com.wealth.common.model.dto.account.AccountDetailDto;
import com.wealth.common.model.dto.account.AccountDto;
import com.wealth.common.model.dto.discover2.Discover2ListDto;
import com.wealth.common.model.dto.discover2.Discover2SettingsDto;
import com.wealth.common.model.dto.discover2.Discover2SettingsRequestDto;
import com.wealth.common.model.dto.invest.HoldingDto;
import com.wealth.common.model.dto.invest.HoldingSaveRequestDto;
import com.wealth.common.model.dto.invest.InvestmentsDto;
import com.wealth.common.model.dto.invest.OrderBlockBoardDto;
import com.wealth.common.model.dto.movie.MovieActionRequestDto;
import com.wealth.common.model.dto.movie.MovieDto;
import com.wealth.common.model.dto.movie.MovieListDto;
import com.wealth.common.model.dto.movie.MovieLinkRequestDto;
import com.wealth.common.model.dto.movie.MoviePartyControlRequestDto;
import com.wealth.common.model.dto.movie.MoviePartyCreateRequestDto;
import com.wealth.common.model.dto.movie.MoviePartyIdRequestDto;
import com.wealth.common.model.dto.movie.MoviePartySignalRequestDto;
import com.wealth.common.model.dto.movie.MoviePartyListDto;
import com.wealth.common.model.dto.movie.MoviePartyStateDto;
import com.wealth.common.model.dto.movie.MovieTicketDto;
import com.wealth.common.model.dto.movie.MovieTicketRequestDto;
import com.wealth.common.model.dto.movie.MovieUploadStartRequestDto;
import com.wealth.common.model.dto.invest.OrderBlockRequestDto;
import com.wealth.common.model.dto.invest.OrderBlockResultDto;
import com.wealth.common.model.dto.invest.PriceHistoryDto;
import com.wealth.common.model.dto.people.PeopleOverviewDto;
import com.wealth.common.model.dto.transaction.TransactionCreateRequestDto;
import com.wealth.common.model.dto.transaction.TransactionDto;
import com.wealth.common.model.dto.transaction.TransactionPageDto;
import com.wealth.common.model.dto.transaction.TransactionPageRequestDto;
import com.wealth.common.model.dto.transaction.WorkflowDecisionRequestDto;
import com.wealth.common.model.dto.transaction.WorkflowJudgeDto;
import com.wealth.common.model.dto.transaction.WorkflowJudgeRequestDto;
import com.wealth.common.model.dto.transaction.WorkflowItemDto;
import com.wealth.common.model.dto.account.AccountSplitDto;
import com.wealth.common.model.dto.account.AccountSubtypeDto;
import com.wealth.common.model.dto.account.AccountsOverviewDto;
import com.wealth.common.model.dto.admin.ApiUsageDto;
import com.wealth.common.model.dto.aichat.AiChatRequestDto;
import com.wealth.common.model.dto.admin.ApiUsageRequestDto;
import com.wealth.common.model.dto.admin.ConnectionDto;
import com.wealth.common.model.dto.admin.DatabaseCopyJobSettingsDto;
import com.wealth.common.model.dto.admin.GmailAppSaveRequestDto;
import com.wealth.common.model.dto.admin.GmailConnectRequestDto;
import com.wealth.common.model.dto.admin.GmailConnectUrlDto;
import com.wealth.common.model.dto.admin.GmailFetchResultDto;
import com.wealth.common.model.dto.admin.JvmCompactDto;
import com.wealth.common.model.dto.admin.JvmStatusDto;
import com.wealth.common.model.dto.admin.GmailSyncRequestDto;
import com.wealth.common.model.dto.admin.GmailSyncStatusDto;
import com.wealth.common.model.dto.admin.GmailFinishRequestDto;
import com.wealth.common.model.dto.admin.GmailPendingItemDto;
import com.wealth.common.model.dto.admin.GmailReviewRequestDto;
import com.wealth.common.model.dto.admin.BrokerHistoryRequestDto;
import com.wealth.common.model.dto.admin.BrokerHistoryResultDto;
import com.wealth.common.model.dto.admin.BrokerUserSaveRequestDto;
import com.wealth.common.model.dto.admin.BrokerUserStatusDto;
import com.wealth.common.model.dto.admin.GrowwSaveRequestDto;
import com.wealth.common.model.dto.admin.GrowwStatusDto;
import com.wealth.common.model.dto.admin.IndstocksSaveRequestDto;
import com.wealth.common.model.dto.admin.DiscoveryJobSettingsDto;
import com.wealth.common.model.dto.admin.EvidenceJobSettingsDto;
import com.wealth.common.model.dto.admin.GmailAutoSaveRequestDto;
import com.wealth.common.model.dto.admin.GmailJobSettingsDto;
import com.wealth.common.model.dto.admin.GmailMailboxRequestDto;
import com.wealth.common.model.dto.admin.AllJobsSwitchDto;
import com.wealth.common.model.dto.admin.InterestJobSettingsDto;
import com.wealth.common.model.dto.admin.ResearchJobSettingsDto;
import com.wealth.common.model.dto.admin.JobSettingsDto;
import com.wealth.common.model.dto.admin.IndstocksStatusDto;
import com.wealth.common.model.dto.admin.GmailStatementResultDto;
import com.wealth.common.model.dto.admin.StatementHistoryDto;
import com.wealth.common.model.dto.admin.StatementDownloadRequestDto;
import com.wealth.common.model.dto.admin.StatementFileDto;
import com.wealth.common.model.dto.admin.StatementRetryRequestDto;
import com.wealth.common.model.dto.admin.StatementUploadRequestDto;
import com.wealth.common.model.dto.admin.GmailStatementRowDto;
import com.wealth.common.model.dto.admin.GmailStatementSettingsRequestDto;
import com.wealth.common.model.dto.admin.GmailStatusDto;
import com.wealth.common.model.dto.admin.ProviderRequestDto;
import com.wealth.common.model.dto.admin.ThirdPartyDto;
import com.wealth.common.model.dto.admin.UsageBatchDto;
import com.wealth.common.model.dto.admin.ThirdPartySaveRequestDto;
import com.wealth.common.model.dto.admin.RoleCreateRequestDto;
import com.wealth.common.model.dto.admin.RoleDto;
import com.wealth.common.model.dto.admin.UserAccessDto;
import com.wealth.common.model.dto.admin.UserActiveRequestDto;
import com.wealth.common.model.dto.admin.UserRemoveRequestDto;
import com.wealth.common.model.dto.admin.UserRemovedDto;
import com.wealth.common.model.dto.admin.UserRoleRequestDto;
import com.wealth.common.model.dto.menu.NavMenuDto;
import com.wealth.common.model.dto.admin.ConnectionRequestDto;
import com.wealth.common.model.dto.admin.KafkaClusterRequestDto;
import com.wealth.common.model.dto.admin.KafkaClustersDto;
import com.wealth.common.model.dto.admin.KafkaPurposeRequestDto;
import com.wealth.common.model.dto.admin.RecordsRequestDto;
import com.wealth.common.model.dto.admin.RoleMenusDto;
import com.wealth.common.model.dto.admin.RolesOverviewDto;
import com.wealth.common.model.dto.admin.SnapshotDto;
import com.wealth.common.model.dto.customer.AccountDeleteRequestDto;
import com.wealth.common.model.dto.customer.LoginRequestDto;
import com.wealth.common.model.dto.customer.LoginResponseDto;
import com.wealth.common.model.dto.customer.PasswordChangeRequestDto;
import com.wealth.common.model.dto.customer.ProfileSaveRequestDto;
import com.wealth.common.model.dto.customer.PasswordResetRequestDto;
import com.wealth.common.model.dto.customer.RegisterRequestDto;
import com.wealth.common.model.dto.customer.UserDto;

// The single Feign client of the BFF; every module adds its calls here. The caller IP goes through as X-Forwarded-For.
@FeignClient(name = "wealth-bss", url = "${wealth.bss.base-url}")
public interface WealthFeignClient {

	@GetMapping(WealthConstants.BSS_ACTUATOR_HEALTH)
	Map<String, Object> health();

	@PostMapping(WealthConstants.BSS_USERS_BASE + WealthConstants.LOGIN)
	ResponseEntity<ApiResponse<LoginResponseDto, Void>> login(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody LoginRequestDto request);

	@PostMapping(WealthConstants.BSS_USERS_BASE + WealthConstants.REGISTER)
	ResponseEntity<ApiResponse<LoginResponseDto, Void>> register(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody RegisterRequestDto request);

	@PostMapping(WealthConstants.BSS_USERS_BASE + WealthConstants.ME)
	ResponseEntity<ApiResponse<UserDto, Void>> me(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_USERS_BASE + WealthConstants.LOGOUT)
	ResponseEntity<ApiResponse<Boolean, Void>> logout(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_USERS_BASE + WealthConstants.PROFILE_SAVE)
	ResponseEntity<ApiResponse<UserDto, Void>> profileSave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody ProfileSaveRequestDto request);

	@PostMapping(WealthConstants.BSS_USERS_BASE + WealthConstants.PASSWORD_CHANGE)
	ResponseEntity<ApiResponse<Boolean, Void>> changePassword(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody PasswordChangeRequestDto request);

	@PostMapping(WealthConstants.BSS_USERS_BASE + WealthConstants.ACCOUNT_DELETE)
	ResponseEntity<ApiResponse<Boolean, Void>> deleteOwnAccount(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody AccountDeleteRequestDto request);

	@PostMapping(WealthConstants.BSS_USERS_BASE + WealthConstants.PASSWORD_RESET)
	ResponseEntity<ApiResponse<Boolean, Void>> resetPassword(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody PasswordResetRequestDto request);

	@PostMapping(WealthConstants.BSS_ADMIN_BASE + WealthConstants.ROLES_LIST)
	ResponseEntity<ApiResponse<RolesOverviewDto, Void>> adminRolesList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ADMIN_BASE + WealthConstants.ROLES_UPDATE_MENUS)
	ResponseEntity<ApiResponse<RoleMenusDto, Void>> adminUpdateRoleMenus(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody RoleMenusDto request);

	@PostMapping(WealthConstants.BSS_ADMIN_BASE + WealthConstants.RECORDS_LIST)
	ResponseEntity<ApiResponse<List<SnapshotDto>, Void>> adminRecordsList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody(required = false) RecordsRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_REDIS_GET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentRedisGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_REDIS_UPDATE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentRedisUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ConnectionRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_REDIS_RESET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentRedisReset(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_REDIS_ACTIVE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentRedisActive(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ConnectionRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_KAFKA_ACTIVE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentKafkaActive(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ConnectionRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_KAFKA_REFRESH)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentKafkaRefreshTime(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ConnectionRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_KAFKA_GET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentKafkaGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_KAFKA_UPDATE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentKafkaUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ConnectionRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_KAFKA_RESET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentKafkaReset(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_KAFKA_CLUSTERS_GET)
	ResponseEntity<ApiResponse<KafkaClustersDto, Void>> environmentKafkaClustersGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_KAFKA_CLUSTER_SAVE)
	ResponseEntity<ApiResponse<KafkaClustersDto, Void>> environmentKafkaClusterSave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody KafkaClusterRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_KAFKA_CLUSTER_DELETE)
	ResponseEntity<ApiResponse<KafkaClustersDto, Void>> environmentKafkaClusterDelete(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody KafkaClusterRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_KAFKA_PURPOSE_SET)
	ResponseEntity<ApiResponse<KafkaClustersDto, Void>> environmentKafkaPurposeSet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody KafkaPurposeRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_POSTGRES_GET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentPostgresGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_POSTGRES_STANDBY_GET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentPostgresStandbyGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_POSTGRES_ACTIVE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentPostgresActive(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ConnectionRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_POSTGRES_STANDBY_ACTIVE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentPostgresStandbyActive(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ConnectionRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_POSTGRES_UPDATE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentPostgresUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ConnectionRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_POSTGRES_RESET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentPostgresReset(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_ADDRESS_SAVE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentAddressSave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ConnectionRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_JOBS_GET)
	ResponseEntity<ApiResponse<JobSettingsDto, Void>> environmentJobsGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_JOBS_UPDATE)
	ResponseEntity<ApiResponse<JobSettingsDto, Void>> environmentJobsUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody JobSettingsDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_JOBS_RESET)
	ResponseEntity<ApiResponse<JobSettingsDto, Void>> environmentJobsReset(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_SIGNUP_GET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentSignupGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_SIGNUP_UPDATE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentSignupUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ConnectionRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_SIGNUP_CLOSE)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentSignupClose(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_SIGNUP_RESET)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> environmentSignupReset(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	// Service to service: no user token, the shared service key instead.
	@PostMapping(WealthConstants.BSS_INTERNAL_SETTINGS_BASE + WealthConstants.INTERNAL_PICK)
	ResponseEntity<ApiResponse<ConnectionDto, Void>> internalSettingsPick(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey, @RequestBody ConnectionRequestDto request);

	// Service to service: the BFF reports its API usage counts to the BSS (shared service key, no user token).
	@PostMapping(WealthConstants.BSS_INTERNAL_USAGE_BASE + WealthConstants.INTERNAL_USAGE_RECORD)
	ResponseEntity<ApiResponse<Integer, Void>> internalUsageRecord(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey, @RequestBody UsageBatchDto batch);

	// Service to service: the BFF's once-a-minute tick for the Angel One fetch (shared service key, no user token). Returns how many users were fetched.
	@PostMapping(WealthConstants.BSS_INTERNAL_BROKER_BASE + WealthConstants.INTERNAL_BROKER_SYNC_DUE)
	ResponseEntity<ApiResponse<Integer, Void>> internalBrokerSyncDue(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey);

	// Service to service: the BFF's once-a-minute tick for the Gmail timed read (shared service key, no user token). Returns how many reads were started.
	@PostMapping(WealthConstants.BSS_INTERNAL_GMAIL_BASE + WealthConstants.INTERNAL_GMAIL_SYNC_DUE)
	ResponseEntity<ApiResponse<Integer, Void>> internalGmailSyncDue(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey);

	// Service to service: the BFF's once-a-minute tick for the daily stock evidence job (shared service key, no user token). Returns 1 when today's run was started.
	@PostMapping(WealthConstants.BSS_INTERNAL_EVIDENCE_BASE + WealthConstants.INTERNAL_EVIDENCE_RUN_DUE)
	ResponseEntity<ApiResponse<Integer, Void>> internalEvidenceRunDue(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey);

	// Service to service: the BFF's hourly tick for the standby database copy (shared service key, no user token). Returns the number of tables copied, 0 when nothing ran.
	@PostMapping(WealthConstants.BSS_INTERNAL_DATABASE_BASE + WealthConstants.INTERNAL_DATABASE_COPY)
	ResponseEntity<ApiResponse<Integer, Void>> internalDatabaseCopy(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey);

	// Service to service: every minute the BSS merges the AI agent's recent writes from the standby into the main. Returns the rows written.
	@PostMapping(WealthConstants.BSS_INTERNAL_DATABASE_BASE + WealthConstants.INTERNAL_DATABASE_PULL_AGENT)
	ResponseEntity<ApiResponse<Integer, Void>> internalDatabasePullAgent(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey);

	// Service to service: the BFF's once-a-minute tick for the nightly interest job (shared service key, no user token). Returns 1 when today's run was started.
	@PostMapping(WealthConstants.BSS_INTERNAL_INTEREST_BASE + WealthConstants.INTERNAL_INTEREST_RUN_DUE)
	ResponseEntity<ApiResponse<Integer, Void>> internalInterestRunDue(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey);

	@PostMapping(WealthConstants.BSS_INTEREST_BASE + WealthConstants.INTEREST_VIEW)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.interest.InterestViewDto, Void>> interestView(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_INTEREST_BASE + WealthConstants.INTEREST_ACCOUNT_UPDATE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.interest.InterestAccountResultDto, Void>> interestUpdateAccount(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.interest.InterestAccountRequestDto request);

	@PostMapping(WealthConstants.BSS_BILLS_BASE + WealthConstants.BILLS_ALERTS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.bills.AlertsDto, Void>> billsAlerts(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_BILLS_BASE + WealthConstants.BILLS_ALERT_CONFIRM)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.bills.AlertsDto, Void>> billsConfirm(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.bills.AlertConfirmRequestDto request);

	@PostMapping(WealthConstants.BSS_BILLS_BASE + WealthConstants.BILLS_ALERT_SKIP)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.bills.AlertsDto, Void>> billsSkip(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.IdRequestDto request);

	@PostMapping(WealthConstants.BSS_BILLS_BASE + WealthConstants.BILLS_SUBSCRIPTIONS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.bills.SubscriptionsDto, Void>> billsSubscriptions(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_BILLS_BASE + WealthConstants.BILLS_SUBSCRIPTION_SAVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.bills.SubscriptionsDto, Void>> billsSaveSubscription(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.bills.SubscriptionRequestDto request);

	@PostMapping(WealthConstants.BSS_BILLS_BASE + WealthConstants.BILLS_SUBSCRIPTION_STATUS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.bills.SubscriptionsDto, Void>> billsSubscriptionStatus(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.bills.SubscriptionStatusRequestDto request);

	@PostMapping(WealthConstants.BSS_BILLS_BASE + WealthConstants.BILLS_SUBSCRIPTION_PAYMENTS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.bills.SubscriptionPaymentsDto, Void>> billsSubscriptionPayments(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.IdRequestDto request);

	@PostMapping(WealthConstants.BSS_BILLS_BASE + WealthConstants.BILLS_SUBSCRIPTION_SKIP)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.bills.SubscriptionsDto, Void>> billsSubscriptionSkip(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.IdRequestDto request);

	@PostMapping(WealthConstants.BSS_BILLS_BASE + WealthConstants.BILLS_SUBSCRIPTION_LINK)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.bills.SubscriptionsDto, Void>> billsSubscriptionLink(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.bills.SubscriptionLinkRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_EVIDENCE_JOBS_GET)
	ResponseEntity<ApiResponse<EvidenceJobSettingsDto, Void>> environmentEvidenceJobGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_EVIDENCE_JOBS_UPDATE)
	ResponseEntity<ApiResponse<EvidenceJobSettingsDto, Void>> environmentEvidenceJobUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody EvidenceJobSettingsDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_EVIDENCE_JOBS_RESET)
	ResponseEntity<ApiResponse<EvidenceJobSettingsDto, Void>> environmentEvidenceJobReset(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_ALL_JOBS_GET)
	ResponseEntity<ApiResponse<AllJobsSwitchDto, Void>> environmentAllJobsGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_ALL_JOBS_UPDATE)
	ResponseEntity<ApiResponse<AllJobsSwitchDto, Void>> environmentAllJobsUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody AllJobsSwitchDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_INTEREST_JOBS_GET)
	ResponseEntity<ApiResponse<InterestJobSettingsDto, Void>> environmentInterestJobGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_INTEREST_JOBS_UPDATE)
	ResponseEntity<ApiResponse<InterestJobSettingsDto, Void>> environmentInterestJobUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody InterestJobSettingsDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_INTEREST_JOBS_RESET)
	ResponseEntity<ApiResponse<InterestJobSettingsDto, Void>> environmentInterestJobReset(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_RESEARCH_JOBS_GET)
	ResponseEntity<ApiResponse<ResearchJobSettingsDto, Void>> environmentResearchJobGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_RESEARCH_JOBS_UPDATE)
	ResponseEntity<ApiResponse<ResearchJobSettingsDto, Void>> environmentResearchJobUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ResearchJobSettingsDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_RESEARCH_JOBS_RESET)
	ResponseEntity<ApiResponse<ResearchJobSettingsDto, Void>> environmentResearchJobReset(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_DISCOVERY_JOBS_GET)
	ResponseEntity<ApiResponse<DiscoveryJobSettingsDto, Void>> environmentDiscoveryJobGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_DISCOVERY_JOBS_UPDATE)
	ResponseEntity<ApiResponse<DiscoveryJobSettingsDto, Void>> environmentDiscoveryJobUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody DiscoveryJobSettingsDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_DISCOVERY_JOBS_RESET)
	ResponseEntity<ApiResponse<DiscoveryJobSettingsDto, Void>> environmentDiscoveryJobReset(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_DATABASE_COPY_JOBS_GET)
	ResponseEntity<ApiResponse<DatabaseCopyJobSettingsDto, Void>> environmentDatabaseCopyJobGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_DATABASE_COPY_JOBS_UPDATE)
	ResponseEntity<ApiResponse<DatabaseCopyJobSettingsDto, Void>> environmentDatabaseCopyJobUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody DatabaseCopyJobSettingsDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_DATABASE_COPY_JOBS_RESET)
	ResponseEntity<ApiResponse<DatabaseCopyJobSettingsDto, Void>> environmentDatabaseCopyJobReset(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	// Service to service: the saved database copy job cron (shared service key, no user token); blank when none is set.
	@PostMapping(WealthConstants.BSS_INTERNAL_DATABASE_BASE + WealthConstants.INTERNAL_DATABASE_COPY_CRON)
	ResponseEntity<ApiResponse<DatabaseCopyJobSettingsDto, Void>> internalDatabaseCopyCron(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_AUTO_SAVE)
	ResponseEntity<ApiResponse<GmailStatusDto, Void>> gmailAutoSave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody GmailAutoSaveRequestDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_GMAIL_JOBS_GET)
	ResponseEntity<ApiResponse<GmailJobSettingsDto, Void>> environmentGmailJobsGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_GMAIL_JOBS_UPDATE)
	ResponseEntity<ApiResponse<GmailJobSettingsDto, Void>> environmentGmailJobsUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody GmailJobSettingsDto request);

	@PostMapping(WealthConstants.BSS_ENVIRONMENT_BASE + WealthConstants.ENV_GMAIL_JOBS_RESET)
	ResponseEntity<ApiResponse<GmailJobSettingsDto, Void>> environmentGmailJobsReset(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ADMIN_BASE + WealthConstants.ROLES_CREATE)
	ResponseEntity<ApiResponse<RoleDto, Void>> adminCreateRole(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody RoleCreateRequestDto request);

	@PostMapping(WealthConstants.BSS_ADMIN_BASE + WealthConstants.USERS_LIST)
	ResponseEntity<ApiResponse<List<UserAccessDto>, Void>> adminUsersList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ADMIN_BASE + WealthConstants.USERS_SET_ROLE)
	ResponseEntity<ApiResponse<UserAccessDto, Void>> adminSetUserRole(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody UserRoleRequestDto request);

	@PostMapping(WealthConstants.BSS_ADMIN_BASE + WealthConstants.USERS_SET_ACTIVE)
	ResponseEntity<ApiResponse<UserAccessDto, Void>> adminSetUserActive(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody UserActiveRequestDto request);

	@PostMapping(WealthConstants.BSS_ADMIN_BASE + WealthConstants.USERS_REMOVE)
	ResponseEntity<ApiResponse<UserRemovedDto, Void>> adminRemoveUser(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody UserRemoveRequestDto request);

	@PostMapping(WealthConstants.BSS_THIRD_PARTY_BASE + WealthConstants.THIRD_PARTY_LIST)
	ResponseEntity<ApiResponse<List<ThirdPartyDto>, Void>> thirdPartyList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_THIRD_PARTY_BASE + WealthConstants.THIRD_PARTY_SAVE)
	ResponseEntity<ApiResponse<ThirdPartyDto, Void>> thirdPartySave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ThirdPartySaveRequestDto request);

	@PostMapping(WealthConstants.BSS_THIRD_PARTY_BASE + WealthConstants.THIRD_PARTY_TEST)
	ResponseEntity<ApiResponse<ThirdPartyDto, Void>> thirdPartyTest(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ProviderRequestDto request);

	@PostMapping(WealthConstants.BSS_THIRD_PARTY_BASE + WealthConstants.THIRD_PARTY_FETCH)
	ResponseEntity<ApiResponse<ThirdPartyDto, Void>> thirdPartyFetch(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ProviderRequestDto request);

	@PostMapping(WealthConstants.BSS_THIRD_PARTY_BASE + WealthConstants.THIRD_PARTY_OVERVIEW)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.admin.ConnectionsOverviewDto, Void>> thirdPartyOverview(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_THIRD_PARTY_BASE + WealthConstants.THIRD_PARTY_REMOVE)
	ResponseEntity<ApiResponse<Boolean, Void>> thirdPartyRemove(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody ProviderRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATUS)
	ResponseEntity<ApiResponse<GmailStatusDto, Void>> gmailStatus(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_CONNECT_URL)
	ResponseEntity<ApiResponse<GmailConnectUrlDto, Void>> gmailConnectUrl(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody GmailConnectRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_CONNECT_FINISH)
	ResponseEntity<ApiResponse<GmailStatusDto, Void>> gmailConnectFinish(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody GmailFinishRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_TEST)
	ResponseEntity<ApiResponse<GmailStatusDto, Void>> gmailTest(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_TEST_MAILBOX)
	ResponseEntity<ApiResponse<GmailStatusDto, Void>> gmailTestMailbox(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody GmailMailboxRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_DISCONNECT_MAILBOX)
	ResponseEntity<ApiResponse<GmailStatusDto, Void>> gmailDisconnectMailbox(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody GmailMailboxRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_DISCONNECT)
	ResponseEntity<ApiResponse<Boolean, Void>> gmailDisconnect(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_APP_SAVE)
	ResponseEntity<ApiResponse<GmailStatusDto, Void>> gmailAppSave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody GmailAppSaveRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_APP_REMOVE)
	ResponseEntity<ApiResponse<Boolean, Void>> gmailAppRemove(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_FETCH)
	ResponseEntity<ApiResponse<GmailFetchResultDto, Void>> gmailFetch(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_SYNC_START)
	ResponseEntity<ApiResponse<GmailSyncStatusDto, Void>> gmailSyncStart(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody GmailSyncRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_SYNC_STATUS)
	ResponseEntity<ApiResponse<GmailSyncStatusDto, Void>> gmailSyncStatus(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_PENDING)
	ResponseEntity<ApiResponse<List<GmailPendingItemDto>, Void>> gmailPending(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_REVIEW)
	ResponseEntity<ApiResponse<Boolean, Void>> gmailReview(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody GmailReviewRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATEMENT_SAVE)
	ResponseEntity<ApiResponse<GmailStatusDto, Void>> gmailStatementSave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody GmailStatementSettingsRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATEMENT_REVEAL)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.admin.GmailStatementSettingsRequestDto, Void>> gmailStatementReveal(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATEMENT_CLEAR)
	ResponseEntity<ApiResponse<GmailStatusDto, Void>> gmailStatementClear(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATEMENTS)
	ResponseEntity<ApiResponse<GmailStatementResultDto, Void>> gmailStatements(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATEMENT_LIST)
	ResponseEntity<ApiResponse<List<GmailStatementRowDto>, Void>> gmailStatementList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATEMENT_HISTORY)
	ResponseEntity<ApiResponse<List<StatementHistoryDto>, Void>> gmailStatementHistory(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATEMENT_UPLOAD)
	ResponseEntity<ApiResponse<GmailStatementResultDto, Void>> gmailStatementUpload(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody StatementUploadRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATEMENT_RETRY)
	ResponseEntity<ApiResponse<GmailStatementResultDto, Void>> gmailStatementRetry(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody StatementRetryRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATEMENT_ACCEPT)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.transaction.BankImportResultDto, Void>> gmailStatementAccept(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.admin.StatementAcceptRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATEMENT_AI)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.admin.GmailStatementResultDto, Void>> gmailStatementAi(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody StatementDownloadRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATEMENT_DOWNLOAD)
	ResponseEntity<ApiResponse<StatementFileDto, Void>> gmailStatementDownload(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody StatementDownloadRequestDto request);

	@PostMapping(WealthConstants.BSS_GMAIL_BASE + WealthConstants.GMAIL_STATEMENT_ROWS)
	ResponseEntity<ApiResponse<List<com.wealth.common.model.dto.admin.StatementRowDto>, Void>> gmailStatementRows(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody StatementDownloadRequestDto request);

	@PostMapping(WealthConstants.BSS_BROKER_BASE + WealthConstants.BROKER_STATUS)
	ResponseEntity<ApiResponse<BrokerUserStatusDto, Void>> brokerStatus(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_BROKER_BASE + WealthConstants.BROKER_SAVE)
	ResponseEntity<ApiResponse<BrokerUserStatusDto, Void>> brokerSave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody BrokerUserSaveRequestDto request);

	@PostMapping(WealthConstants.BSS_BROKER_BASE + WealthConstants.BROKER_TEST)
	ResponseEntity<ApiResponse<BrokerUserStatusDto, Void>> brokerTest(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_BROKER_BASE + WealthConstants.BROKER_FETCH)
	ResponseEntity<ApiResponse<BrokerUserStatusDto, Void>> brokerFetch(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_BROKER_BASE + WealthConstants.BROKER_FETCH_ALL)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.admin.BrokerFetchAllDto, Void>> brokerFetchAll(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_BROKER_BASE + WealthConstants.BROKER_HISTORY_STATUS)
	ResponseEntity<ApiResponse<BrokerHistoryResultDto, Void>> brokerHistoryStatus(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_BROKER_BASE + WealthConstants.BROKER_HISTORY)
	ResponseEntity<ApiResponse<BrokerHistoryResultDto, Void>> brokerHistory(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody(required = false) BrokerHistoryRequestDto request);

	@PostMapping(WealthConstants.BSS_BROKER_BASE + WealthConstants.BROKER_VALUES)
	ResponseEntity<ApiResponse<BrokerUserSaveRequestDto, Void>> brokerValues(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_BROKER_BASE + WealthConstants.BROKER_REMOVE)
	ResponseEntity<ApiResponse<Boolean, Void>> brokerRemove(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_REWARDS_BASE + WealthConstants.REWARDS_VIEW)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.reward.RewardsViewDto, Void>> rewardsView(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_REWARDS_BASE + WealthConstants.REWARDS_OFFERS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.reward.OffersDto, Void>> rewardsOffers(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_REWARDS_BASE + WealthConstants.REWARDS_OFFER_SAVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.reward.OffersDto, Void>> rewardsOfferSave(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.reward.OfferDto request);

	@PostMapping(WealthConstants.BSS_REWARDS_BASE + WealthConstants.REWARDS_OFFER_DELETE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.reward.OffersDto, Void>> rewardsOfferDelete(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.IdRequestDto request);

	@PostMapping(WealthConstants.BSS_TAX_BASE + WealthConstants.TAX_SUMMARY)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.tax.TaxSummaryDto, Void>> taxSummary(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.tax.TaxRequestDto request);

	@PostMapping(WealthConstants.BSS_TAX_BASE + WealthConstants.TAX_INPUTS_SAVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.tax.TaxSummaryDto, Void>> taxInputsSave(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.tax.TaxInputsDto request);

	@PostMapping(WealthConstants.BSS_STOCKS_BASE + WealthConstants.STOCKS_SEARCH)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.invest.StockListDto, Void>> stocksSearch(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.invest.StockSearchRequestDto request);

	@PostMapping(WealthConstants.BSS_ZERODHA_BASE + WealthConstants.BROKER_STATUS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.admin.ZerodhaStatusDto, Void>> zerodhaStatus(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ZERODHA_BASE + WealthConstants.BROKER_SAVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.admin.ZerodhaStatusDto, Void>> zerodhaSave(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.admin.ZerodhaSaveRequestDto request);

	@PostMapping(WealthConstants.BSS_ZERODHA_BASE + WealthConstants.ZERODHA_SESSION)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.admin.ZerodhaStatusDto, Void>> zerodhaSession(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.admin.ZerodhaSessionRequestDto request);

	@PostMapping(WealthConstants.BSS_ZERODHA_BASE + WealthConstants.BROKER_FETCH)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.admin.ZerodhaStatusDto, Void>> zerodhaFetch(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ZERODHA_BASE + WealthConstants.BROKER_REMOVE)
	ResponseEntity<ApiResponse<Boolean, Void>> zerodhaRemove(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_UPSTOX_BASE + WealthConstants.BROKER_STATUS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.admin.UpstoxStatusDto, Void>> upstoxStatus(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_UPSTOX_BASE + WealthConstants.BROKER_SAVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.admin.UpstoxStatusDto, Void>> upstoxSave(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.admin.UpstoxSaveRequestDto request);

	@PostMapping(WealthConstants.BSS_UPSTOX_BASE + WealthConstants.UPSTOX_SESSION)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.admin.UpstoxStatusDto, Void>> upstoxSession(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.admin.UpstoxSessionRequestDto request);

	@PostMapping(WealthConstants.BSS_UPSTOX_BASE + WealthConstants.BROKER_FETCH)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.admin.UpstoxStatusDto, Void>> upstoxFetch(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_UPSTOX_BASE + WealthConstants.BROKER_REMOVE)
	ResponseEntity<ApiResponse<Boolean, Void>> upstoxRemove(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_INDSTOCKS_BASE + WealthConstants.BROKER_STATUS)
	ResponseEntity<ApiResponse<IndstocksStatusDto, Void>> indstocksStatus(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_INDSTOCKS_BASE + WealthConstants.BROKER_SAVE)
	ResponseEntity<ApiResponse<IndstocksStatusDto, Void>> indstocksSave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody IndstocksSaveRequestDto request);

	@PostMapping(WealthConstants.BSS_INDSTOCKS_BASE + WealthConstants.BROKER_TEST)
	ResponseEntity<ApiResponse<IndstocksStatusDto, Void>> indstocksTest(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_INDSTOCKS_BASE + WealthConstants.BROKER_REMOVE)
	ResponseEntity<ApiResponse<Boolean, Void>> indstocksRemove(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_AI_CHAT_BASE + WealthConstants.AI_CHAT_ASK)
	ResponseEntity<ApiResponse<String, Void>> aiChatAsk(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody AiChatRequestDto request);

	@PostMapping(WealthConstants.BSS_API_USAGE_BASE + WealthConstants.API_USAGE_LIST)
	ResponseEntity<ApiResponse<ApiUsageDto, Void>> apiUsageList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody(required = false) ApiUsageRequestDto request);

	@PostMapping(WealthConstants.BSS_JVM_BASE + WealthConstants.JVM_STATUS)
	ResponseEntity<ApiResponse<JvmStatusDto, Void>> jvmStatus(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_JVM_BASE + WealthConstants.JVM_COMPACT)
	ResponseEntity<ApiResponse<JvmCompactDto, Void>> jvmCompact(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ORDER_BLOCK_BASE + WealthConstants.ORDER_BLOCK_SCAN)
	ResponseEntity<ApiResponse<OrderBlockResultDto, Void>> orderBlockScan(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody OrderBlockRequestDto request);

	@PostMapping(WealthConstants.BSS_ORDER_BLOCK_BASE + WealthConstants.ORDER_BLOCK_BOARD)
	ResponseEntity<ApiResponse<OrderBlockBoardDto, Void>> orderBlockBoard(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);
	@PostMapping(WealthConstants.BSS_GROWW_BASE + WealthConstants.BROKER_STATUS)
	ResponseEntity<ApiResponse<GrowwStatusDto, Void>> growwStatus(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GROWW_BASE + WealthConstants.BROKER_SAVE)
	ResponseEntity<ApiResponse<GrowwStatusDto, Void>> growwSave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody GrowwSaveRequestDto request);

	@PostMapping(WealthConstants.BSS_GROWW_BASE + WealthConstants.BROKER_TEST)
	ResponseEntity<ApiResponse<GrowwStatusDto, Void>> growwTest(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_GROWW_BASE + WealthConstants.BROKER_REMOVE)
	ResponseEntity<ApiResponse<Boolean, Void>> growwRemove(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);


	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_LIST)
	ResponseEntity<ApiResponse<MovieListDto, Void>> movieList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_ACTION)
	ResponseEntity<ApiResponse<MovieListDto, Void>> movieAction(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody MovieActionRequestDto request);

	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_UPLOAD_START)
	ResponseEntity<ApiResponse<MovieDto, Void>> movieUploadStart(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody MovieUploadStartRequestDto request);

	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_UPLOAD_COMPLETE)
	ResponseEntity<ApiResponse<MovieDto, Void>> movieUploadComplete(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @PathVariable("id") String id);

	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_TICKET)
	ResponseEntity<ApiResponse<MovieTicketDto, Void>> movieTicket(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody MovieTicketRequestDto request);

	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_UPLOAD_LINK)
	ResponseEntity<ApiResponse<MovieDto, Void>> movieLink(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody MovieLinkRequestDto request);

	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_PARTY_LIST)
	ResponseEntity<ApiResponse<MoviePartyListDto, Void>> moviePartyList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_PARTY_CREATE)
	ResponseEntity<ApiResponse<MoviePartyListDto, Void>> moviePartyCreate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody MoviePartyCreateRequestDto request);

	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_PARTY_JOIN)
	ResponseEntity<ApiResponse<MoviePartyStateDto, Void>> moviePartyJoin(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody MoviePartyIdRequestDto request);

	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_PARTY_STATE)
	ResponseEntity<ApiResponse<MoviePartyStateDto, Void>> moviePartyState(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody MoviePartyIdRequestDto request);

	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_PARTY_CONTROL)
	ResponseEntity<ApiResponse<MoviePartyStateDto, Void>> moviePartyControl(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody MoviePartyControlRequestDto request);

	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_PARTY_SIGNAL)
	ResponseEntity<ApiResponse<Boolean, Void>> moviePartySignal(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody MoviePartySignalRequestDto request);

	@PostMapping(WealthConstants.BSS_MOVIE_BASE + WealthConstants.MOVIE_PARTY_CLOSE)
	ResponseEntity<ApiResponse<MoviePartyListDto, Void>> moviePartyClose(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody MoviePartyIdRequestDto request);

	// Service to service: the BFF's once-a-minute tick for the order block scan (shared service key, no user token). Returns 1 when a scan was started.
	@PostMapping(WealthConstants.BSS_INTERNAL_ORDER_BLOCK_BASE + WealthConstants.INTERNAL_ORDER_BLOCK_RUN_DUE)
	ResponseEntity<ApiResponse<Integer, Void>> internalOrderBlockRunDue(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey);

	@PostMapping(WealthConstants.BSS_DISCOVER2_BASE + WealthConstants.DISCOVER2_LIST)
	ResponseEntity<ApiResponse<Discover2ListDto, Void>> discover2List(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_DISCOVER2_BASE + WealthConstants.DISCOVER2_SETTINGS_GET)
	ResponseEntity<ApiResponse<Discover2SettingsDto, Void>> discover2SettingsGet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_DISCOVER2_BASE + WealthConstants.DISCOVER2_SETTINGS_UPDATE)
	ResponseEntity<ApiResponse<Discover2SettingsDto, Void>> discover2SettingsUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody Discover2SettingsRequestDto request);

	@PostMapping(WealthConstants.BSS_DISCOVER2_BASE + WealthConstants.DISCOVER2_SETTINGS_RESET)
	ResponseEntity<ApiResponse<Discover2SettingsDto, Void>> discover2SettingsReset(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	// Service to service: the BFF's once-a-minute tick for AI Discover 2 (shared service key, no user token). Returns 1 when a step was started.
	@PostMapping(WealthConstants.BSS_INTERNAL_DISCOVER2_BASE + WealthConstants.INTERNAL_DISCOVER2_RUN_DUE)
	ResponseEntity<ApiResponse<Integer, Void>> internalDiscover2RunDue(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_VIEW)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoIdeasDto, Void>> videoIdeasView(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@org.springframework.web.bind.annotation.RequestParam(value = WealthConstants.VIDEO_IDEAS_CHANNEL_PARAM, required = false) String channelId);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_GATHER)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoIdeasDto, Void>> videoIdeasGather(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@org.springframework.web.bind.annotation.RequestParam(value = WealthConstants.VIDEO_IDEAS_CHANNEL_PARAM, required = false) String channelId);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_DECIDE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoIdeasDto, Void>> videoIdeasDecide(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoIdeaDecisionDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNELS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannels(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_SAVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannelSave(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_YOUTUBE_CHECK)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannelYoutubeCheck(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_YOUTUBE_FORGET)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannelYoutubeForget(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_REMOVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannelRemove(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_YOUTUBE_CONNECT_URL)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelConnectDto, Void>> videoChannelYoutubeConnectUrl(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelConnectDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_YOUTUBE_CONNECT_FINISH)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannelYoutubeConnectFinish(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelConnectDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_CONNECT_URL)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelConnectDto, Void>> videoChannelBlogConnectUrl(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelConnectDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_CONNECT_FINISH)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannelBlogConnectFinish(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelConnectDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_SET)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannelBlogSet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_BLOGS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannelBlogBlogs(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_POSTS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannelBlogPosts(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_CHECK)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannelBlogCheck(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_FORGET)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannelBlogForget(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_SEO)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoChannelsDto, Void>> videoChannelBlogSeo(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoChannelDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_AI_KEYS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiKeysDto, Void>> videoAiKeys(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_AI_KEY_CREATE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiKeysDto, Void>> videoAiKeyCreate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.AiKeyDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_AI_KEY_REVOKE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiKeysDto, Void>> videoAiKeyRevoke(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.AiKeyDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_AI_KEY_REMOVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiKeysDto, Void>> videoAiKeyRemove(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.AiKeyDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_AI_KEY_CALLS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiKeysDto, Void>> videoAiKeyCalls(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.AiKeyDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_GUIDES)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoGuidesDto, Void>> videoGuides(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoGuideDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_GUIDE_SAVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoGuidesDto, Void>> videoGuideSave(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoGuideDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_GUIDE_RESTORE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoGuidesDto, Void>> videoGuideRestore(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoGuideDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_RENDER)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiCallResultDto, Void>> renderLaptops(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_RENDER_CREATE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiCallResultDto, Void>> renderLaptopCreate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.AiKeyDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_RENDER_REVOKE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiCallResultDto, Void>> renderLaptopRevoke(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.AiKeyDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_CHARACTERS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiCallResultDto, Void>> videoCharacters(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.AiCallRequestDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_RENDER_CLOUD)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiCallResultDto, Void>> renderCloud(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.AiCallRequestDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_RENDER_REMOVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiCallResultDto, Void>> renderLaptopRemove(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.AiKeyDto request);

	@PostMapping(WealthConstants.BSS_RENDER_KEY_CALL)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiCallResultDto, Void>> renderKeyCall(@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.videoideas.AiCallRequestDto request);

	// Public: no token. The AI's key is in the body; the caller's address is passed on for the BSS rate limit.
	@PostMapping(WealthConstants.BSS_AI_KEY_CALL)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.AiCallResultDto, Void>> aiKeyCall(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.videoideas.AiCallRequestDto request);

	@PostMapping(WealthConstants.BSS_VIDEO_IDEAS_BASE + WealthConstants.VIDEO_IDEAS_ADD)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.videoideas.VideoIdeasDto, Void>> videoIdeasAdd(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.videoideas.VideoIdeaDto request);

	@PostMapping(WealthConstants.BSS_BLOG_BASE + WealthConstants.BLOG_VIEW)
	ResponseEntity<ApiResponse<List<com.wealth.common.model.dto.blog.BlogPostDto>, Void>> blogView(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_BLOG_BASE + WealthConstants.BLOG_POST)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.blog.BlogPostDto, Void>> blogPost(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.blog.BlogPostRequestDto request);

	// Service to service: the BFF's once-a-minute tick for the daily Video ideas run (shared service key, no user token). Returns 1 when the run was started.
	@PostMapping(WealthConstants.BSS_INTERNAL_VIDEO_IDEAS_BASE + WealthConstants.INTERNAL_VIDEO_IDEAS_RUN_DUE)
	ResponseEntity<ApiResponse<Integer, Void>> internalVideoIdeasRunDue(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey);

	@PostMapping(WealthConstants.BSS_MENUS_BASE + WealthConstants.MENUS_LIST)
	ResponseEntity<ApiResponse<List<NavMenuDto>, Void>> menusList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_LIST)
	ResponseEntity<ApiResponse<AccountsOverviewDto, Void>> accountsList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_INVESTMENTS_BASE + WealthConstants.INVESTMENTS_REFRESH)
	ResponseEntity<ApiResponse<InvestmentsDto, Void>> investmentsRefresh(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_REFRESH)
	ResponseEntity<ApiResponse<AccountsOverviewDto, Void>> accountsRefresh(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_INVESTMENTS_BASE + WealthConstants.INVESTMENTS_HOLDING_SAVE)
	ResponseEntity<ApiResponse<HoldingDto, Void>> investmentsSaveHolding(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody HoldingSaveRequestDto request);

	@PostMapping(WealthConstants.BSS_INVESTMENTS_BASE + WealthConstants.INVESTMENTS_HOLDING_CLOSE)
	ResponseEntity<ApiResponse<InvestmentsDto, Void>> investmentsCloseHolding(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.invest.HoldingCloseRequestDto request);

	@PostMapping(WealthConstants.BSS_EVIDENCE_BASE + WealthConstants.EVIDENCE_COLLECT)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.advisor.EvidenceRunDto, Void>> evidenceCollect(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_EVIDENCE_BASE + WealthConstants.EVIDENCE_STATUS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.advisor.EvidenceRunDto, Void>> evidenceStatus(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_EVIDENCE_BASE + WealthConstants.EVIDENCE_LIST)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.advisor.EvidenceDto, Void>> evidenceList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ADVISOR_BASE + WealthConstants.ADVISOR_LIST)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.advisor.AdvisorListDto, Void>> advisorList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ADVISOR_BASE + WealthConstants.ADVISOR_RUN)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.advisor.AdvisorRunDto, Void>> advisorRun(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.advisor.AdvisorRequestDto request);

	@PostMapping(WealthConstants.BSS_ADVISOR_BASE + WealthConstants.ADVISOR_RUN_ALL)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.advisor.AdvisorListDto, Void>> advisorRunAll(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ADVISOR_BASE + WealthConstants.ADVISOR_DETAIL)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.advisor.AdvisorRunDto, Void>> advisorDetail(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.advisor.AdvisorRequestDto request);

	@PostMapping(WealthConstants.BSS_ADVISOR_BASE + WealthConstants.ADVISOR_SCORECARD)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.advisor.AdvisorScorecardDto, Void>> advisorScorecard(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ADVISOR_BASE + WealthConstants.ADVISOR_DISCOVER)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.advisor.DiscoverListDto, Void>> advisorDiscover(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_LIFE_BASE + WealthConstants.LIFE_VIEW)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.life.LifeViewDto, Void>> lifeView(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_LIFE_BASE + WealthConstants.LIFE_PLANNER_VIEW)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.life.LifePlannerDto, Void>> lifePlannerView(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_LIFE_BASE + WealthConstants.LIFE_PLANNER_CALC)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.life.LifePlannerResultDto, Void>> lifePlannerCalc(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.life.LifePlannerAnswersDto answers);

	@PostMapping(WealthConstants.BSS_LIFE_BASE + WealthConstants.LIFE_PLANNER_SAVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.life.LifePlannerResultDto, Void>> lifePlannerSave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.life.LifePlannerAnswersDto answers);

	@PostMapping(WealthConstants.BSS_LIFE_BASE + WealthConstants.LIFE_PLANNER_DELETE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.life.LifePlannerDto, Void>> lifePlannerDelete(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_LIFE_BASE + WealthConstants.LIFE_PLAN)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.life.LifeViewDto, Void>> lifePlan(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_INVESTMENTS_BASE + WealthConstants.INVESTMENTS_PRICE_HISTORY)
	ResponseEntity<ApiResponse<PriceHistoryDto, Void>> investmentsPriceHistory(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_INVESTMENTS_BASE + WealthConstants.INVESTMENTS_PRICE_CLOSES)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.invest.PriceChartDto, Void>> investmentsPriceCloses(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.invest.PriceChartRequestDto request);

	@PostMapping(WealthConstants.BSS_INVESTMENTS_BASE + WealthConstants.INVESTMENTS_LIST)
	ResponseEntity<ApiResponse<InvestmentsDto, Void>> investmentsList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_INVESTMENTS_BASE + WealthConstants.INVESTMENTS_BOND_LIST)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.invest.BondListDto, Void>> investmentsBondList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_INVESTMENTS_BASE + WealthConstants.INVESTMENTS_BOND_LOOKUP)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.invest.BondLookupDto, Void>> investmentsBondLookup(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.invest.BondLookupRequestDto request);

	@PostMapping(WealthConstants.BSS_INVESTMENTS_BASE + WealthConstants.INVESTMENTS_BOND_SAVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.invest.BondDto, Void>> investmentsBondSave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.invest.BondSaveRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_LIST)
	ResponseEntity<ApiResponse<PeopleOverviewDto, Void>> peopleList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_REFRESH)
	ResponseEntity<ApiResponse<PeopleOverviewDto, Void>> peopleRefresh(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_SPLIT_CREATE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.BillSplitDto, Void>> peopleSplitCreate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.SplitCreateRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_SPLIT_CANCEL)
	ResponseEntity<ApiResponse<Boolean, Void>> peopleSplitCancel(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.IdRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_ENTRY_CREATE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.PersonEntryResultDto, Void>> peopleEntryCreate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.PersonEntryRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_SHARE_PAID)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.SharePaidResultDto, Void>> peopleSharePaid(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.SharePaidRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_ROUNDOFF)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.RoundOffResultDto, Void>> peopleRoundOff(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.RoundOffRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_RECORDS_UPDATE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.RecordStatusResultDto, Void>> peopleRecordsUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.RecordStatusRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_SAVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.PersonSaveResultDto, Void>> peopleSave(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.PersonSaveRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_REMINDER_EMAIL)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.ReminderSendResultDto, Void>> peopleReminderEmail(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.ReminderSendRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_REMINDER_SMS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.ReminderSendResultDto, Void>> peopleReminderSms(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.ReminderSendRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_REMINDER_SMS_CANCEL)
	ResponseEntity<ApiResponse<Boolean, Void>> peopleReminderSmsCancel(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.IdRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_REMINDER_SMS_TEST)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.ReminderSendResultDto, Void>> peopleReminderSmsTest(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_SHARE_UPDATE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.ShareUpdateResultDto, Void>> peopleShareUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.ShareUpdateRequestDto request);

	// Public: no token. Only the caller's address is passed on, for the BSS rate limit.
	@PostMapping(WealthConstants.BSS_OPEN_BASE + WealthConstants.OPEN_MENU)
	ResponseEntity<ApiResponse<List<com.wealth.common.model.dto.open.OpenMenuDto>, Void>> openMenu(@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_OPEN_BASE + WealthConstants.OPEN_BANK_RATES)
	ResponseEntity<ApiResponse<List<com.wealth.common.model.dto.open.OpenBankRateDto>, Void>> openBankRates(@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_LEND_VIEW_BASE + WealthConstants.LEND_VIEW_VIEW)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.LendViewDto, Void>> lendView(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.LendViewRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_MERGE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.PersonMergeResultDto, Void>> peopleMerge(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.PersonMergeRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_REPAYMENT_DECIDE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.RepaymentDecideResultDto, Void>> peopleRepaymentDecide(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.RepaymentDecideRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_ALIAS_OPTIONS)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.AliasOptionsDto, Void>> peopleAliasOptions(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.IdRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_ALIAS_LINK)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.AliasLinkResultDto, Void>> peopleAliasLink(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.AliasLinkRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_COMMENT_CREATE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.CommentCreateResultDto, Void>> peopleCommentCreate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.CommentCreateRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_ENTRY_NOTE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.EntryNoteResultDto, Void>> peopleEntryNote(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.EntryNoteRequestDto request);

	@PostMapping(WealthConstants.BSS_PEOPLE_BASE + WealthConstants.PEOPLE_REQUEST_DECIDE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.RequestDecideResultDto, Void>> peopleRequestDecide(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.RequestDecideRequestDto request);

	@PostMapping(WealthConstants.BSS_LEND_VIEW_BASE + WealthConstants.LEND_VIEW_PAID)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.LendPaidResultDto, Void>> lendPaid(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.LendPaidRequestDto request);

	@PostMapping(WealthConstants.BSS_LEND_VIEW_BASE + WealthConstants.LEND_VIEW_REMARK)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.people.LendRemarkResultDto, Void>> lendRemark(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.people.LendRemarkRequestDto request);

	@PostMapping(WealthConstants.BSS_SMS_DEVICE_CREATE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.sms.SmsDeviceDto, Void>> smsDeviceCreate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.sms.SmsDeviceCreateRequestDto request);

	@PostMapping(WealthConstants.BSS_SMS_DEVICE_LIST)
	ResponseEntity<ApiResponse<java.util.List<com.wealth.common.model.dto.sms.SmsDeviceDto>, Void>> smsDeviceList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_SMS_DEVICE_REVOKE)
	ResponseEntity<ApiResponse<Boolean, Void>> smsDeviceRevoke(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.IdRequestDto request);

	// Public: no token. Only the caller's address is passed on, for the BSS rate limit.
	@PostMapping(WealthConstants.BSS_SMS_PUSH)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.sms.SmsPushResultDto, Void>> smsPush(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.sms.SmsPushRequestDto request);

	// Public: no token. The phone owner's banks with the shared sender names to read.
	@PostMapping(WealthConstants.BSS_SMS_BANKS)
	ResponseEntity<ApiResponse<List<com.wealth.common.model.dto.sms.SmsBankDto>, Void>> smsBanks(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.sms.SmsTokenRequestDto request);

	// Public: no token. The phone takes the SMS reminders queued for it.
	@PostMapping(WealthConstants.BSS_SMS_OUTBOX)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.sms.SmsOutboxResultDto, Void>> smsOutbox(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.sms.SmsTokenRequestDto request);

	// Public: no token. The phone says which queued reminders it sent or could not send.
	@PostMapping(WealthConstants.BSS_SMS_SENT)
	ResponseEntity<ApiResponse<Boolean, Void>> smsSent(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.sms.SmsSentRequestDto request);

	// Public: no token. The phone suggests a sender name for one of its owner's banks.
	@PostMapping(WealthConstants.BSS_SMS_SUGGEST)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.sms.SmsBankDto, Void>> smsSuggest(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.sms.SmsSuggestRequestDto request);

	@PostMapping(WealthConstants.BSS_SMS_SENDERS_LIST)
	ResponseEntity<ApiResponse<List<com.wealth.common.model.dto.sms.SmsSenderDto>, Void>> smsSendersList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_SMS_SENDERS_DECIDE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.sms.SmsSenderDto, Void>> smsSendersDecide(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.sms.SmsSenderDecideRequestDto request);

	@PostMapping(WealthConstants.BSS_SMS_SENDERS_ADD)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.sms.SmsSenderDto, Void>> smsSendersAdd(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.sms.SmsSenderAddRequestDto request);

	@PostMapping(WealthConstants.BSS_SMS_SENDERS_UPDATE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.sms.SmsSenderDto, Void>> smsSendersUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.sms.SmsSenderUpdateRequestDto request);

	@PostMapping(WealthConstants.BSS_SMS_SENDERS_DELETE)
	ResponseEntity<ApiResponse<Void, Void>> smsSendersDelete(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.IdRequestDto request);

	@PostMapping(WealthConstants.BSS_CLAUDE_WORK_LIST)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.claudework.ClaudeWorkResultDto, Void>> claudeWorkList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_CLAUDE_WORK_ADD)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.claudework.ClaudeWorkResultDto.Item, Void>> claudeWorkAdd(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.claudework.ClaudeWorkAddRequestDto request);

	@PostMapping(WealthConstants.BSS_CLAUDE_WORK_STOP)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.claudework.ClaudeWorkResultDto.Item, Void>> claudeWorkStop(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.claudework.ClaudeWorkStopRequestDto request);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_CREATE)
	ResponseEntity<ApiResponse<AccountDto, Void>> accountsCreate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody AccountCreateRequestDto request);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_BALANCE_RECORD)
	ResponseEntity<ApiResponse<BalanceRecordResultDto, Void>> accountsRecordBalance(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody BalanceRecordRequestDto request);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_CARD_UPDATE)
	ResponseEntity<ApiResponse<AccountDto, Void>> accountsUpdateCard(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.account.AccountCardRequestDto request);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_BILLING_UPDATE)
	ResponseEntity<ApiResponse<AccountDto, Void>> accountsUpdateBilling(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.account.AccountBillingRequestDto request);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_FD_TERMS_UPDATE)
	ResponseEntity<ApiResponse<AccountDto, Void>> accountsUpdateFdTerms(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody FdTermsRequestDto request);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_CLOSE)
	ResponseEntity<ApiResponse<AccountDto, Void>> accountsClose(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody AccountIdRequestDto request);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_UPDATE)
	ResponseEntity<ApiResponse<AccountDto, Void>> accountsUpdate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.account.AccountUpdateRequestDto request);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_REOPEN)
	ResponseEntity<ApiResponse<AccountDto, Void>> accountsReopen(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody AccountIdRequestDto request);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_LIST)
	ResponseEntity<ApiResponse<TransactionPageDto, Void>> transactionsList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody TransactionPageRequestDto request);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_SUMMARY)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.transaction.TransactionSummaryDto, Void>> transactionsSummary(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody TransactionPageRequestDto request);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_REFRESH)
	ResponseEntity<ApiResponse<TransactionPageDto, Void>> transactionsRefresh(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_CREATE)
	ResponseEntity<ApiResponse<TransactionDto, Void>> transactionsCreate(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody TransactionCreateRequestDto request);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_WORKFLOW_LIST)
	ResponseEntity<ApiResponse<List<WorkflowItemDto>, Void>> transactionsWorkflowList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_WORKFLOW_DECIDE)
	ResponseEntity<ApiResponse<Boolean, Void>> transactionsWorkflowDecide(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody WorkflowDecisionRequestDto request);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_WORKFLOW_JUDGE)
	ResponseEntity<ApiResponse<WorkflowJudgeDto, Void>> transactionsWorkflowJudge(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody WorkflowJudgeRequestDto request);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_DELETE)
	ResponseEntity<ApiResponse<Boolean, Void>> transactionsDelete(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody IdRequestDto request);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_CATEGORY_SIMILAR)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.transaction.CategorySimilarDto, Void>> transactionsCategorySimilar(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.transaction.CategorySetRequestDto request);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_CATEGORY_SET)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.transaction.CategorySetResultDto, Void>> transactionsCategorySet(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.transaction.CategorySetRequestDto request);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_CATEGORY_RENAME)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.transaction.CategorySetResultDto, Void>> transactionsCategoryRename(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.transaction.CategoryRenameRequestDto request);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_CATEGORY_RULES)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.transaction.CategoryRuleListDto, Void>> transactionsCategoryRules(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_TRANSACTIONS_BASE + WealthConstants.TRANSACTIONS_CATEGORY_RULE_DELETE)
	ResponseEntity<ApiResponse<Boolean, Void>> transactionsCategoryRuleDelete(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody IdRequestDto request);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_DETAIL)
	ResponseEntity<ApiResponse<AccountDetailDto, Void>> accountsDetail(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody IdRequestDto request);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_SUBTYPES)
	ResponseEntity<ApiResponse<List<AccountSubtypeDto>, Void>> accountsSubtypes(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_NET_WORTH_HISTORY)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.account.NetWorthHistoryDto, Void>> accountsNetWorthHistory(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody com.wealth.common.model.dto.account.NetWorthHistoryRequestDto request);

	@PostMapping(WealthConstants.BSS_ACCOUNTS_BASE + WealthConstants.ACCOUNTS_SPLITS_LIST)
	ResponseEntity<ApiResponse<List<AccountSplitDto>, Void>> accountsSplitsList(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody AccountIdRequestDto request);
	@PostMapping(WealthConstants.BSS_FINVU_AA_BASE + WealthConstants.FINVU_AA_CONFIG)
	ResponseEntity<ApiResponse<Map<String, Object>, Void>> finvuConfiguration(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_FINVU_AA_BASE + WealthConstants.FINVU_AA_CONSENT_REQUEST)
	ResponseEntity<ApiResponse<Map<String, Object>, Void>> finvuConsentRequest(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody Map<String, Object> request);

	@PostMapping(WealthConstants.BSS_FINVU_AA_BASE + WealthConstants.FINVU_AA_CONSENT_STATUS)
	ResponseEntity<ApiResponse<Map<String, Object>, Void>> finvuConsentStatus(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody Map<String, Object> request);

	@PostMapping(WealthConstants.BSS_FINVU_AA_BASE + WealthConstants.FINVU_AA_FI_REQUEST)
	ResponseEntity<ApiResponse<Map<String, Object>, Void>> finvuFiRequest(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody Map<String, Object> request);

	@PostMapping(WealthConstants.BSS_FINVU_AA_BASE + WealthConstants.FINVU_AA_FI_STATUS)
	ResponseEntity<ApiResponse<Map<String, Object>, Void>> finvuFiStatus(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody Map<String, Object> request);

	@PostMapping(WealthConstants.BSS_FINVU_AA_BASE + WealthConstants.FINVU_AA_FI_FETCH)
	ResponseEntity<ApiResponse<Map<String, Object>, Void>> finvuFiFetch(
			@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip,
			@RequestBody Map<String, Object> request);

	@PostMapping(WealthConstants.BSS_PASSKEYS_BASE + WealthConstants.PASSKEY_LOGIN_START)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.passkey.PasskeyStartDto, Void>> passkeyLoginStart(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.passkey.PasskeyStartRequestDto request);

	@PostMapping(WealthConstants.BSS_PASSKEYS_BASE + WealthConstants.PASSKEY_LOGIN_FINISH)
	ResponseEntity<ApiResponse<LoginResponseDto, Void>> passkeyLoginFinish(
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.passkey.PasskeyFinishRequestDto request);

	@PostMapping(WealthConstants.BSS_PASSKEYS_BASE + WealthConstants.PASSKEY_REGISTER_START)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.passkey.PasskeyStartDto, Void>> passkeyRegisterStart(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.passkey.PasskeyStartRequestDto request);

	@PostMapping(WealthConstants.BSS_PASSKEYS_BASE + WealthConstants.PASSKEY_REGISTER_FINISH)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.passkey.PasskeyListDto, Void>> passkeyRegisterFinish(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.passkey.PasskeyFinishRequestDto request);

	@PostMapping(WealthConstants.BSS_PASSKEYS_BASE + WealthConstants.PASSKEY_LIST)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.passkey.PasskeyListDto, Void>> passkeyList(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_PASSKEYS_BASE + WealthConstants.PASSKEY_REMOVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.passkey.PasskeyListDto, Void>> passkeyRemove(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.IdRequestDto request);
	@PostMapping(WealthConstants.BSS_TAX_BASE + WealthConstants.TAX_HOLDING_DATE_SAVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.tax.TaxSummaryDto, Void>> taxHoldingDateSave(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.tax.TaxHoldingDateDto request);

	@PostMapping(WealthConstants.BSS_JOBS_BASE + WealthConstants.JOBS_GET)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.jobs.JobSearchDto, Void>> jobsGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_JOBS_BASE + WealthConstants.JOBS_SAVE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.jobs.JobSearchDto, Void>> jobsSave(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.jobs.JobProfileDto request);

	@PostMapping(WealthConstants.BSS_JOBS_BASE + WealthConstants.JOBS_CLEAR)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.jobs.JobSearchDto, Void>> jobsClear(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);

	@PostMapping(WealthConstants.BSS_JOBS_BASE + WealthConstants.JOBS_RESUME_PARSE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.jobs.JobResumeSuggestionDto, Void>> jobsResumeParse(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.jobs.JobResumeRequestDto request);

	@PostMapping(WealthConstants.BSS_JOBS_BASE + WealthConstants.JOBS_HIDE)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.jobs.JobSearchDto, Void>> jobsHide(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip, @RequestBody com.wealth.common.model.dto.IdRequestDto request);

	// Service to service: the BFF's nightly job feed run asks which searches to make (shared service key, no user token).
	@PostMapping(WealthConstants.BSS_INTERNAL_JOB_FEED_BASE + WealthConstants.INTERNAL_JOB_FEED_TARGETS)
	ResponseEntity<ApiResponse<java.util.List<com.wealth.common.model.dto.jobs.JobFeedTargetDto>, Void>> internalJobFeedTargets(
			@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey);

	// Service to service: the postings one search found. Returns how many the BSS stored.
	@PostMapping(WealthConstants.BSS_INTERNAL_JOB_FEED_BASE + WealthConstants.INTERNAL_JOB_FEED_INGEST)
	ResponseEntity<ApiResponse<Integer, Void>> internalJobFeedIngest(@RequestHeader(value = WealthConstants.HEADER_SERVICE_KEY, required = false) String serviceKey,
			@RequestBody com.wealth.common.model.dto.jobs.JobFeedBatchDto batch);

	@PostMapping(WealthConstants.BSS_JOBS_BASE + WealthConstants.JOBS_ALERTS_FETCH)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.jobs.JobAlertResultDto, Void>> jobsAlertsFetch(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestHeader(value = WealthConstants.HEADER_FORWARDED_FOR, required = false) String ip);
}
