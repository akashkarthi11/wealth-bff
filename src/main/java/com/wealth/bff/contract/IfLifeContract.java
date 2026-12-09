package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.life.LifeViewDto;

// AI Life for the signed-in user's own figures; the BSS reads only that user's rows.
@RequestMapping(WealthConstants.LIFE_BASE)
public interface IfLifeContract {

	@PostMapping(WealthConstants.LIFE_VIEW)
	ResponseEntity<ApiResponse<LifeViewDto, Void>> view(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	// Starts the plan in the background and returns the screen as it stands; the screen reads /view until the plan is ready.
	@PostMapping(WealthConstants.LIFE_PLAN)
	ResponseEntity<ApiResponse<LifeViewDto, Void>> plan(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;
}
