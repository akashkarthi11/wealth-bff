package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfJobsContract;
import com.wealth.bff.validator.JobsValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.jobs.JobProfileDto;
import com.wealth.common.model.dto.jobs.JobResumeRequestDto;
import com.wealth.common.model.dto.jobs.JobResumeSuggestionDto;
import com.wealth.common.model.dto.jobs.JobSearchDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class JobsController extends WealthBaseController implements IfJobsContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(JobsController.class);

	private final WealthFeignClient feignClient;

	public JobsController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<JobSearchDto, Void>> get(String authorization) throws KarthiException {
		LOGGER.info("Entering jobs get BFF");
		return handleResponse(feignClient.jobsGet(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<JobSearchDto, Void>> save(String authorization, JobProfileDto request) throws KarthiException {
		LOGGER.info("Entering jobs save BFF");
		JobsValidator.validateProfile(request);
		return handleResponse(feignClient.jobsSave(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<JobSearchDto, Void>> clear(String authorization) throws KarthiException {
		LOGGER.info("Entering jobs clear BFF");
		return handleResponse(feignClient.jobsClear(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<com.wealth.common.model.dto.jobs.JobAlertResultDto, Void>> fetchAlerts(String authorization) throws KarthiException {
		LOGGER.info("Entering jobs alerts fetch BFF");
		return handleResponse(feignClient.jobsAlertsFetch(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<JobSearchDto, Void>> hide(String authorization, IdRequestDto request) throws KarthiException {
		LOGGER.info("Entering jobs hide BFF");
		JobsValidator.validateId(request);
		return handleResponse(feignClient.jobsHide(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<JobResumeSuggestionDto, Void>> parseResume(String authorization, JobResumeRequestDto request) throws KarthiException {
		LOGGER.info("Entering jobs resume parse BFF");
		JobsValidator.validateResume(request);
		return handleResponse(feignClient.jobsResumeParse(authorization, RequestHeaderUtil.getIp(), request));
	}
}
