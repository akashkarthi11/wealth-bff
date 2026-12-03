package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.advisor.AdvisorListDto;
import com.wealth.common.model.dto.advisor.AdvisorRequestDto;
import com.wealth.common.model.dto.advisor.AdvisorRunDto;
import com.wealth.common.model.dto.advisor.AdvisorScorecardDto;
import com.wealth.common.model.dto.advisor.DiscoverListDto;

// The Stock Advisor for the signed-in admin's own holdings; the BSS checks the role and the owner of every run.
@RequestMapping(WealthConstants.ADVISOR_BASE)
public interface IfAdvisorContract {

	@PostMapping(WealthConstants.ADVISOR_LIST)
	ResponseEntity<ApiResponse<AdvisorListDto, Void>> list(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.ADVISOR_RUN)
	ResponseEntity<ApiResponse<AdvisorRunDto, Void>> run(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody AdvisorRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ADVISOR_RUN_ALL)
	ResponseEntity<ApiResponse<AdvisorListDto, Void>> runAll(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.ADVISOR_DETAIL)
	ResponseEntity<ApiResponse<AdvisorRunDto, Void>> detail(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody AdvisorRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ADVISOR_SCORECARD)
	ResponseEntity<ApiResponse<AdvisorScorecardDto, Void>> scorecard(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	// AI Discover: the shares that passed and where the search stands, for any signed-in user.
	@PostMapping(WealthConstants.ADVISOR_DISCOVER)
	ResponseEntity<ApiResponse<DiscoverListDto, Void>> discover(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;
}
