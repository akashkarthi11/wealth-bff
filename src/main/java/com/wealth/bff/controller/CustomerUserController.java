package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfCustomerUserContract;
import com.wealth.bff.validator.CustomerUserValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.customer.AccountDeleteRequestDto;
import com.wealth.common.model.dto.customer.LoginRequestDto;
import com.wealth.common.model.dto.customer.LoginResponseDto;
import com.wealth.common.model.dto.customer.PasswordChangeRequestDto;
import com.wealth.common.model.dto.customer.ProfileSaveRequestDto;
import com.wealth.common.model.dto.customer.PasswordResetRequestDto;
import com.wealth.common.model.dto.customer.RegisterRequestDto;
import com.wealth.common.model.dto.customer.UserDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class CustomerUserController extends WealthBaseController implements IfCustomerUserContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(CustomerUserController.class);

	private final WealthFeignClient feignClient;

	public CustomerUserController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<LoginResponseDto, Void>> login(LoginRequestDto request) throws KarthiException {
		LOGGER.info("Entering login BFF");
		CustomerUserValidator.validateLogin(request);
		return handleResponse(feignClient.login(RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<LoginResponseDto, Void>> register(RegisterRequestDto request)
			throws KarthiException {
		LOGGER.info("Entering register BFF");
		CustomerUserValidator.validateRegister(request);
		return handleResponse(feignClient.register(RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<UserDto, Void>> me(String authorization) throws KarthiException {
		LOGGER.info("Entering me BFF");
		return handleResponse(feignClient.me(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<Boolean, Void>> logout(String authorization) throws KarthiException {
		LOGGER.info("Entering logout BFF");
		return handleResponse(feignClient.logout(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<UserDto, Void>> profileSave(String authorization, ProfileSaveRequestDto request) throws KarthiException {
		LOGGER.info("Entering profileSave BFF");
		CustomerUserValidator.validateProfile(request);
		return handleResponse(feignClient.profileSave(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<Boolean, Void>> changePassword(String authorization, PasswordChangeRequestDto request) throws KarthiException {
		LOGGER.info("Entering changePassword BFF");
		CustomerUserValidator.validatePasswordChange(request);
		return handleResponse(feignClient.changePassword(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<Boolean, Void>> deleteOwnAccount(String authorization, AccountDeleteRequestDto request) throws KarthiException {
		LOGGER.info("Entering deleteOwnAccount BFF");
		CustomerUserValidator.validateAccountDelete(request);
		return handleResponse(feignClient.deleteOwnAccount(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<Boolean, Void>> resetPassword(String authorization,
			PasswordResetRequestDto request) throws KarthiException {
		LOGGER.info("Entering resetPassword BFF");
		CustomerUserValidator.validatePasswordReset(request);
		return handleResponse(feignClient.resetPassword(authorization, RequestHeaderUtil.getIp(), request));
	}

}
