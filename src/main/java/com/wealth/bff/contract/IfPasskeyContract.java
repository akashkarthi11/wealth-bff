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
import com.wealth.common.model.dto.customer.LoginResponseDto;
import com.wealth.common.model.dto.passkey.PasskeyFinishRequestDto;
import com.wealth.common.model.dto.passkey.PasskeyListDto;
import com.wealth.common.model.dto.passkey.PasskeyStartDto;
import com.wealth.common.model.dto.passkey.PasskeyStartRequestDto;

// Passkeys: the two login calls are public; the others are the signed-in user's own passkeys.
@RequestMapping(WealthConstants.PASSKEYS_BASE)
public interface IfPasskeyContract {

	@PostMapping(WealthConstants.PASSKEY_LOGIN_START)
	ResponseEntity<ApiResponse<PasskeyStartDto, Void>> loginStart(@RequestBody PasskeyStartRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.PASSKEY_LOGIN_FINISH)
	ResponseEntity<ApiResponse<LoginResponseDto, Void>> loginFinish(@RequestBody PasskeyFinishRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.PASSKEY_REGISTER_START)
	ResponseEntity<ApiResponse<PasskeyStartDto, Void>> registerStart(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody PasskeyStartRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.PASSKEY_REGISTER_FINISH)
	ResponseEntity<ApiResponse<PasskeyListDto, Void>> registerFinish(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody PasskeyFinishRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.PASSKEY_LIST)
	ResponseEntity<ApiResponse<PasskeyListDto, Void>> list(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.PASSKEY_REMOVE)
	ResponseEntity<ApiResponse<PasskeyListDto, Void>> remove(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody IdRequestDto request) throws KarthiException;
}
