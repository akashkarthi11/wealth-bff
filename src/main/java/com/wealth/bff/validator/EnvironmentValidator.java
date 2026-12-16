package com.wealth.bff.validator;

import java.util.regex.Pattern;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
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

// Edge check only: the text looks like host:port (a Kafka list may have commas and spaces) and the username and password are not too long.
// The BSS checks the real rules and that the address answers.
public final class EnvironmentValidator {

	private static final Pattern SHAPE = Pattern.compile("^[A-Za-z0-9.:, -]+$");
	private static final Pattern SERVICE_ADDRESS = Pattern.compile("^https?://[A-Za-z0-9.:-]+/?$");

	private EnvironmentValidator() {
	}

	public static void validateAddress(ConnectionRequestDto request) {
		String text = request == null ? null : request.getUrl();
		if (text == null || text.isBlank() || text.length() > WealthConstants.ENVIRONMENT_ADDRESS_MAX_LENGTH || !SHAPE.matcher(text).matches()) {
			throw new KarthiException(BaseError.ENVIRONMENT_ADDRESS_INVALID);
		}
		if (tooLong(request.getUsername(), WealthConstants.CREDENTIAL_USERNAME_MAX) || tooLong(request.getPassword(), WealthConstants.CREDENTIAL_PASSWORD_MAX)) {
			throw new KarthiException(BaseError.ENVIRONMENT_CREDENTIALS_INVALID);
		}
	}

	// An extra Kafka cluster: name, servers and login type are there and nothing is far too long. The BSS decides the exact rules.
	public static void validateKafkaCluster(KafkaClusterRequestDto request) {
		if (request == null || blank(request.getName()) || request.getName().length() > WealthConstants.KAFKA_NAME_MAX || blank(request.getServers())
				|| request.getServers().length() > WealthConstants.ENVIRONMENT_ADDRESS_MAX_LENGTH || blank(request.getMechanism())
				|| request.getMechanism().length() > WealthConstants.KAFKA_NAME_MAX
				|| (request.getCaPath() != null && request.getCaPath().length() > WealthConstants.KAFKA_PATH_MAX)) {
			throw new KarthiException(BaseError.KAFKA_CLUSTER_INVALID);
		}
		if (tooLong(request.getUsername(), WealthConstants.CREDENTIAL_USERNAME_MAX) || tooLong(request.getPassword(), WealthConstants.CREDENTIAL_PASSWORD_MAX)) {
			throw new KarthiException(BaseError.KAFKA_CLUSTER_INVALID);
		}
	}

	public static void validateKafkaClusterName(KafkaClusterRequestDto request) {
		if (request == null || blank(request.getName()) || request.getName().length() > WealthConstants.KAFKA_NAME_MAX) {
			throw new KarthiException(BaseError.KAFKA_CLUSTER_INVALID);
		}
	}

	public static void validateKafkaPurpose(KafkaPurposeRequestDto request) {
		if (request == null || blank(request.getPurpose()) || request.getPurpose().length() > WealthConstants.KAFKA_NAME_MAX
				|| (request.getCluster() != null && request.getCluster().length() > WealthConstants.KAFKA_NAME_MAX)) {
			throw new KarthiException(BaseError.KAFKA_CLUSTER_INVALID);
		}
	}

	private static boolean blank(String text) {
		return text == null || text.isBlank();
	}

	// The Active / Inactive switch (Redis, a second Redis by key, and Kafka): the request must say true or false. The BSS decides who may switch.
	public static void validateActive(ConnectionRequestDto request) {
		if (request == null || request.getEnabled() == null) {
			throw new KarthiException(BaseError.PROVIDER_INVALID);
		}
	}

	// A service address (http://host:port): the key is one of the two known ones and the text has only URL characters. The BSS checks the rest.
	// Edge check only: a number must be there. The BSS decides the allowed range.
	public static void validateRefreshTime(ConnectionRequestDto request) {
		if (request == null || request.getRefreshSeconds() == null) {
			throw new KarthiException(BaseError.REFRESH_TIME_INVALID);
		}
	}

	// The job settings: a body with a short list of intervals. The BSS decides which numbers are allowed.
	public static void validateJobs(JobSettingsDto request) {
		if (request == null || request.getMinutes() == null || request.getMinutes().isEmpty() || request.getMinutes().size() > WealthConstants.JOB_MINUTES_LIST_MAX
				|| request.getMinutes().stream().anyMatch(java.util.Objects::isNull)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	// The evidence job settings: a body is there. The BSS decides which start times are allowed. The read-only last-run fields are ignored.
	public static void validateEvidenceJob(EvidenceJobSettingsDto request) {
		if (request == null) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	// The overall jobs switch: a body is there.
	public static void validateAllJobs(AllJobsSwitchDto request) {
		if (request == null) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	// The interest job settings: a body is there. The BSS decides which start times are allowed. The read-only last-run fields are ignored.
	public static void validateInterestJob(InterestJobSettingsDto request) {
		if (request == null) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	// The news research job settings: a body is there. The BSS decides which intervals are allowed. The read-only last-run fields are ignored.
	public static void validateResearchJob(ResearchJobSettingsDto request) {
		if (request == null) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	// AI Discover's daily debate cap: a body is there. The BSS decides which caps are allowed.
	public static void validateDiscoveryJob(DiscoveryJobSettingsDto request) {
		if (request == null) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	// The database copy job settings: a body is required. The BSS decides whether the cron and the copy target (standby, second, both) are valid.
	public static void validateDatabaseCopyJob(DatabaseCopyJobSettingsDto request) {
		if (request == null) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	// The Gmail job settings: a body with a short list of intervals (and, when sent, a short list for the statements read). The BSS decides which numbers are allowed.
	public static void validateGmailJobs(GmailJobSettingsDto request) {
		if (request == null || request.getMinutes() == null || request.getMinutes().isEmpty() || request.getMinutes().size() > WealthConstants.JOB_MINUTES_LIST_MAX
				|| request.getMinutes().stream().anyMatch(java.util.Objects::isNull)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		if (request.getStatementMinutes() != null && (request.getStatementMinutes().isEmpty() || request.getStatementMinutes().size() > WealthConstants.JOB_MINUTES_LIST_MAX
				|| request.getStatementMinutes().stream().anyMatch(java.util.Objects::isNull))) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateServiceAddress(ConnectionRequestDto request) {
		String key = request == null ? null : request.getKey();
		String url = request == null ? null : request.getUrl();
		boolean knownKey = WealthConstants.SETTING_UI_TO_BFF.equals(key) || WealthConstants.SETTING_BFF_TO_BSS.equals(key);
		if (!knownKey || url == null || url.isBlank() || url.length() > WealthConstants.CONNECTION_URL_MAX_LENGTH || !SERVICE_ADDRESS.matcher(url).matches()) {
			throw new KarthiException(BaseError.CONNECTION_ADDRESS_INVALID);
		}
	}

	// The sign-up access code: present and not too long. The BSS checks the minimum length and the characters.
	public static void validateAccessCode(ConnectionRequestDto request) {
		String code = request == null ? null : request.getPassword();
		if (code == null || code.isEmpty() || tooLong(code, WealthConstants.CREDENTIAL_PASSWORD_MAX)) {
			throw new KarthiException(BaseError.ENVIRONMENT_CREDENTIALS_INVALID);
		}
	}

	private static boolean tooLong(String text, int max) {
		return text != null && text.length() > max;
	}
}
