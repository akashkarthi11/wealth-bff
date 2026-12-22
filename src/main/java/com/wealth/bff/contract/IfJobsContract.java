package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.jobs.JobProfileDto;
import com.wealth.common.model.dto.jobs.JobResumeRequestDto;
import com.wealth.common.model.dto.jobs.JobResumeSuggestionDto;
import com.wealth.common.model.dto.jobs.JobSearchDto;

// The signed-in user's Job search answers and links. Every call is for the caller's own data.
@RequestMapping(WealthConstants.JOBS_BASE)
public interface IfJobsContract {

	@PostMapping(WealthConstants.JOBS_GET)
	ResponseEntity<ApiResponse<JobSearchDto, Void>> get(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.JOBS_SAVE)
	ResponseEntity<ApiResponse<JobSearchDto, Void>> save(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody JobProfileDto request) throws KarthiException;

	@PostMapping(WealthConstants.JOBS_CLEAR)
	ResponseEntity<ApiResponse<JobSearchDto, Void>> clear(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.JOBS_ALERTS_FETCH)
	ResponseEntity<ApiResponse<com.wealth.common.model.dto.jobs.JobAlertResultDto, Void>> fetchAlerts(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.JOBS_HIDE)
	ResponseEntity<ApiResponse<JobSearchDto, Void>> hide(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody IdRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.JOBS_RESUME_PARSE)
	ResponseEntity<ApiResponse<JobResumeSuggestionDto, Void>> parseResume(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody JobResumeRequestDto request) throws KarthiException;
}
