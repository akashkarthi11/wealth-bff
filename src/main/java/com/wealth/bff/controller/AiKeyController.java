package com.wealth.bff.controller;

import java.util.regex.Pattern;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.constants.WealthConstants;
import com.wealth.bff.contract.IfAiKeyContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.ApiResponseTemplate;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.videoideas.AiCallRequestDto;
import com.wealth.common.model.dto.videoideas.AiCallResultDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class AiKeyController extends WealthBaseController implements IfAiKeyContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(AiKeyController.class);
	private static final Pattern CALL_NAME = Pattern.compile(WealthConstants.AI_CALL_EDGE_NAME_PATTERN);
	static final String NOTE_NO_KEY = "No key was sent, or it is not a key of this app.";
	static final String NOTE_UNKNOWN_CALL = "This call is not known. Ask start for the list of calls.";
	static final String NOTE_TOO_LONG = "Something sent is longer than it may be.";

	private final WealthFeignClient feignClient;
	private final ApiResponseTemplate responseTemplate;

	public AiKeyController(WealthFeignClient feignClient, ApiResponseTemplate responseTemplate) {
		this.feignClient = feignClient;
		this.responseTemplate = responseTemplate;
	}

	// Edge check only: the shape. A badly shaped call is answered in the same form as any other, so the AI can read why. The BSS checks the key.
	// The key is never written to the log, here or in a refusal.
	@Override
	public ResponseEntity<ApiResponse<AiCallResultDto, Void>> call(AiCallRequestDto request) throws KarthiException {
		LOGGER.info("Entering AI key call BFF");
		if (request == null || request.getKey() == null || request.getKey().isBlank() || request.getKey().length() > WealthConstants.AI_CALL_EDGE_KEY_MAX) {
			return refused(null, WealthConstants.AI_CALL_CODE_KEY_INVALID, NOTE_NO_KEY);
		}
		if (request.getCall() == null || !CALL_NAME.matcher(request.getCall()).matches()) {
			return refused(null, WealthConstants.AI_CALL_CODE_UNKNOWN_CALL, NOTE_UNKNOWN_CALL);
		}
		if (longer(request.getChannelId(), WealthConstants.AI_CALL_EDGE_ID_MAX) || longer(request.getIdeaId(), WealthConstants.AI_CALL_EDGE_ID_MAX) || longer(request.getKind(), WealthConstants.AI_CALL_EDGE_ID_MAX)
				|| longer(request.getText(), WealthConstants.AI_CALL_EDGE_TEXT_MAX)) {
			return refused(request.getCall(), WealthConstants.AI_CALL_CODE_REFUSED, NOTE_TOO_LONG);
		}
		// The caller's address as this server saw it, never one sent in the body.
		String ip = RequestHeaderUtil.getIp();
		request.setIp(ip);
		return handleResponse(feignClient.aiKeyCall(ip, request));
	}

	// Same edge check as an AI call; the BSS checks the laptop's key and every size.
	@Override
	public ResponseEntity<ApiResponse<AiCallResultDto, Void>> render(AiCallRequestDto request) throws KarthiException {
		if (request == null || request.getKey() == null || request.getKey().isBlank() || request.getKey().length() > WealthConstants.AI_CALL_EDGE_KEY_MAX) {
			return refused(null, WealthConstants.AI_CALL_CODE_KEY_INVALID, NOTE_NO_KEY);
		}
		if (request.getCall() == null || !CALL_NAME.matcher(request.getCall()).matches()) {
			return refused(null, WealthConstants.AI_CALL_CODE_UNKNOWN_CALL, NOTE_UNKNOWN_CALL);
		}
		String ip = RequestHeaderUtil.getIp();
		request.setIp(ip);
		return handleResponse(feignClient.renderKeyCall(ip, request));
	}

	private ResponseEntity<ApiResponse<AiCallResultDto, Void>> refused(String call, String code, String note) {
		AiCallResultDto result = new AiCallResultDto();
		result.setCall(call);
		result.setOk(false);
		result.setCode(code);
		result.setNote(note);
		return responseTemplate.apires(result, BaseError.Success);
	}

	private static boolean longer(String text, int max) {
		return text != null && text.length() > max;
	}
}
