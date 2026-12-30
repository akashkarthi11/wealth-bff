package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.GrowwSaveRequestDto;
import com.wealth.common.model.dto.admin.GrowwStatusDto;

// The signed-in user's own Groww connection (token, test, remove). Every call is for the caller's own token.
@RequestMapping(WealthConstants.GROWW_BASE)
public interface IfGrowwContract {

	@PostMapping(WealthConstants.BROKER_STATUS)
	ResponseEntity<ApiResponse<GrowwStatusDto, Void>> status(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.BROKER_SAVE)
	ResponseEntity<ApiResponse<GrowwStatusDto, Void>> save(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody GrowwSaveRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.BROKER_TEST)
	ResponseEntity<ApiResponse<GrowwStatusDto, Void>> test(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.BROKER_REMOVE)
	ResponseEntity<ApiResponse<Boolean, Void>> remove(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;
}
