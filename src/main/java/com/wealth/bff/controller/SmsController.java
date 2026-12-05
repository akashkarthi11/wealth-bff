package com.wealth.bff.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfSmsContract;
import com.wealth.bff.validator.SmsValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.sms.SmsDeviceCreateRequestDto;
import com.wealth.common.model.dto.sms.SmsDeviceDto;
import com.wealth.common.model.dto.sms.SmsPushRequestDto;
import com.wealth.common.model.dto.sms.SmsPushResultDto;
import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.model.dto.sms.SmsBankDto;
import com.wealth.common.model.dto.sms.SmsSenderAddRequestDto;
import com.wealth.common.model.dto.sms.SmsSenderDecideRequestDto;
import com.wealth.common.model.dto.sms.SmsSenderDto;
import com.wealth.common.model.dto.sms.SmsSenderUpdateRequestDto;
import com.wealth.common.model.dto.sms.SmsSuggestRequestDto;
import com.wealth.common.model.dto.sms.SmsTokenRequestDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class SmsController extends WealthBaseController implements IfSmsContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(SmsController.class);

	private final WealthFeignClient feignClient;

	public SmsController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<SmsDeviceDto, Void>> createDevice(String authorization, SmsDeviceCreateRequestDto request) throws KarthiException {
		LOGGER.info("Entering sms device create BFF");
		SmsValidator.validateCreate(request);
		return handleResponse(feignClient.smsDeviceCreate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<List<SmsDeviceDto>, Void>> listDevices(String authorization) throws KarthiException {
		LOGGER.info("Entering sms device list BFF");
		return handleResponse(feignClient.smsDeviceList(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<Boolean, Void>> revokeDevice(String authorization, IdRequestDto request) throws KarthiException {
		LOGGER.info("Entering sms device revoke BFF");
		SmsValidator.validateId(request);
		return handleResponse(feignClient.smsDeviceRevoke(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<SmsPushResultDto, Void>> push(SmsPushRequestDto request) throws KarthiException {
		LOGGER.info("Entering sms push BFF");
		SmsValidator.validatePush(request);
		return handleResponse(feignClient.smsPush(RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<List<SmsBankDto>, Void>> banks(SmsTokenRequestDto request) throws KarthiException {
		LOGGER.info("Entering sms banks BFF");
		SmsValidator.validateToken(request == null ? null : request.getToken());
		SmsValidator.validateStatus(request.getStatus());
		return handleResponse(feignClient.smsBanks(RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<com.wealth.common.model.dto.sms.SmsOutboxResultDto, Void>> outbox(SmsTokenRequestDto request) throws KarthiException {
		LOGGER.info("Entering sms outbox BFF");
		SmsValidator.validateToken(request == null ? null : request.getToken());
		SmsValidator.validateStatus(request.getStatus());
		return handleResponse(feignClient.smsOutbox(RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<Boolean, Void>> sent(com.wealth.common.model.dto.sms.SmsSentRequestDto request) throws KarthiException {
		LOGGER.info("Entering sms sent BFF");
		SmsValidator.validateSent(request);
		return handleResponse(feignClient.smsSent(RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<SmsBankDto, Void>> suggest(SmsSuggestRequestDto request) throws KarthiException {
		LOGGER.info("Entering sms suggest BFF");
		SmsValidator.validateToken(request == null ? null : request.getToken());
		SmsValidator.validateStatus(request.getStatus());
		SmsValidator.validateSender(request.getBank(), request.getSender());
		return handleResponse(feignClient.smsSuggest(RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<List<SmsSenderDto>, Void>> listSenders(String authorization) throws KarthiException {
		LOGGER.info("Entering sms senders list BFF");
		return handleResponse(feignClient.smsSendersList(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<SmsSenderDto, Void>> decideSender(String authorization, SmsSenderDecideRequestDto request) throws KarthiException {
		LOGGER.info("Entering sms senders decide BFF");
		if (request == null || request.getId() == null || request.getId().length() != WealthConstants.USAGE_USER_ID_LENGTH) {
			throw new KarthiException(BaseError.SMS_SENDER_NOT_FOUND);
		}
		return handleResponse(feignClient.smsSendersDecide(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<SmsSenderDto, Void>> addSender(String authorization, SmsSenderAddRequestDto request) throws KarthiException {
		LOGGER.info("Entering sms senders add BFF");
		SmsValidator.validateSender(request == null ? null : request.getBank(), request == null ? null : request.getSender());
		return handleResponse(feignClient.smsSendersAdd(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<SmsSenderDto, Void>> updateSender(String authorization, SmsSenderUpdateRequestDto request) throws KarthiException {
		LOGGER.info("Entering sms senders update BFF");
		if (request == null || request.getId() == null || request.getId().length() != WealthConstants.USAGE_USER_ID_LENGTH) {
			throw new KarthiException(BaseError.SMS_SENDER_NOT_FOUND);
		}
		SmsValidator.validateSender(request.getBank(), request.getSender());
		return handleResponse(feignClient.smsSendersUpdate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<Void, Void>> deleteSender(String authorization, IdRequestDto request) throws KarthiException {
		LOGGER.info("Entering sms senders delete BFF");
		if (request == null || request.getId() == null || request.getId().length() != WealthConstants.USAGE_USER_ID_LENGTH) {
			throw new KarthiException(BaseError.SMS_SENDER_NOT_FOUND);
		}
		return handleResponse(feignClient.smsSendersDelete(authorization, RequestHeaderUtil.getIp(), request));
	}
}
