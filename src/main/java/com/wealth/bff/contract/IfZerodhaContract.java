package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.ZerodhaSaveRequestDto;
import com.wealth.common.model.dto.admin.ZerodhaSessionRequestDto;
import com.wealth.common.model.dto.admin.ZerodhaStatusDto;

// The signed-in user's own Zerodha connection (keys, the sign-in of the day, fetch, remove). Every call is for the caller's own keys.
@RequestMapping(WealthConstants.ZERODHA_BASE)
public interface IfZerodhaContract {

	@PostMapping(WealthConstants.BROKER_STATUS)
	ResponseEntity<ApiResponse<ZerodhaStatusDto, Void>> status(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.BROKER_SAVE)
	ResponseEntity<ApiResponse<ZerodhaStatusDto, Void>> save(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody ZerodhaSaveRequestDto request)
			throws KarthiException;

	@PostMapping(WealthConstants.ZERODHA_SESSION)
	ResponseEntity<ApiResponse<ZerodhaStatusDto, Void>> session(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody ZerodhaSessionRequestDto request)
			throws KarthiException;

	@PostMapping(WealthConstants.BROKER_FETCH)
	ResponseEntity<ApiResponse<ZerodhaStatusDto, Void>> fetch(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.BROKER_REMOVE)
	ResponseEntity<ApiResponse<Boolean, Void>> remove(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;
}
