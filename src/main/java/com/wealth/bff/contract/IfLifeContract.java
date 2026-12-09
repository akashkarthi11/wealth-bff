package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.life.LifePlannerAnswersDto;
import com.wealth.common.model.dto.life.LifePlannerDto;
import com.wealth.common.model.dto.life.LifePlannerResultDto;
import com.wealth.common.model.dto.life.LifeViewDto;

// AI Life for the signed-in user's own figures; the BSS reads only that user's rows.
@RequestMapping(WealthConstants.LIFE_BASE)
public interface IfLifeContract {

	@PostMapping(WealthConstants.LIFE_VIEW)
	ResponseEntity<ApiResponse<LifeViewDto, Void>> view(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	// Starts the plan in the background and returns the screen as it stands; the screen reads /view until the plan is ready.
	@PostMapping(WealthConstants.LIFE_PLAN)
	ResponseEntity<ApiResponse<LifeViewDto, Void>> plan(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	// The planner's start: figures read from the user's own data, their saved answers and the result for them.
	@PostMapping(WealthConstants.LIFE_PLANNER_VIEW)
	ResponseEntity<ApiResponse<LifePlannerDto, Void>> plannerView(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	// The result for these answers, by rule; nothing is stored.
	@PostMapping(WealthConstants.LIFE_PLANNER_CALC)
	ResponseEntity<ApiResponse<LifePlannerResultDto, Void>> plannerCalc(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody LifePlannerAnswersDto answers)
			throws KarthiException;

	@PostMapping(WealthConstants.LIFE_PLANNER_SAVE)
	ResponseEntity<ApiResponse<LifePlannerResultDto, Void>> plannerSave(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody LifePlannerAnswersDto answers)
			throws KarthiException;

	// Deletes the user's saved answers.
	@PostMapping(WealthConstants.LIFE_PLANNER_DELETE)
	ResponseEntity<ApiResponse<LifePlannerDto, Void>> plannerDelete(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;
}
