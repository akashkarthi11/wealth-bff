package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.UpstoxSaveRequestDto;
import com.wealth.common.model.dto.admin.UpstoxSessionRequestDto;
import com.wealth.common.model.dto.admin.UpstoxStatusDto;

// The signed-in user's own Upstox connection (keys, the sign-in of the day, fetch, remove). Every call is for the caller's own keys.
@RequestMapping(WealthConstants.UPSTOX_BASE)
public interface IfUpstoxContract {

	@PostMapping(WealthConstants.BROKER_STATUS)
	ResponseEntity<ApiResponse<UpstoxStatusDto, Void>> status(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.BROKER_SAVE)
	ResponseEntity<ApiResponse<UpstoxStatusDto, Void>> save(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody UpstoxSaveRequestDto request)
			throws KarthiException;

	@PostMapping(WealthConstants.UPSTOX_SESSION)
	ResponseEntity<ApiResponse<UpstoxStatusDto, Void>> session(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody UpstoxSessionRequestDto request)
			throws KarthiException;

	@PostMapping(WealthConstants.BROKER_FETCH)
	ResponseEntity<ApiResponse<UpstoxStatusDto, Void>> fetch(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.BROKER_REMOVE)
	ResponseEntity<ApiResponse<Boolean, Void>> remove(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;
}
