package com.wealth.bff.validator;

import java.util.List;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.jobs.JobProfileDto;
import com.wealth.common.model.dto.jobs.JobResumeRequestDto;

// Edge checks only: shapes and sizes. The BSS cleans every answer and checks the ranges again.
public final class JobsValidator {

	private JobsValidator() {
	}

	public static void validateProfile(JobProfileDto request) {
		if (request == null || bad(request.getTargetRole()) || request.getTargetRole().isBlank() || badList(request.getOtherRoles()) || badList(request.getSkills()) || badList(request.getLocations())
				|| (request.getWorkMode() != null && bad(request.getWorkMode()))) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateResume(JobResumeRequestDto request) {
		String content = request == null ? null : request.getContentBase64();
		if (content == null || content.isBlank() || content.length() > WealthConstants.JOBS_EDGE_RESUME_MAX) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	private static boolean bad(String value) {
		return value == null || value.length() > WealthConstants.JOBS_EDGE_TEXT_MAX;
	}

	private static boolean badList(List<String> values) {
		return values != null && (values.size() > WealthConstants.JOBS_EDGE_LIST_MAX || values.stream().anyMatch(v -> bad(v)));
	}

	public static void validateId(IdRequestDto request) {
		if (request == null || request.getId() == null || request.getId().length() != WealthConstants.JOBS_EDGE_ID_LENGTH) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}
}
