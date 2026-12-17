package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;

// AI chat: one question in, one answer out, answered by the BSS. Any signed-in user.
@RequestMapping(WealthConstants.AI_CHAT_BASE)
public interface IfAiChatContract {

	@PostMapping(value = WealthConstants.AI_CHAT_ASK, consumes = "text/plain")
	ResponseEntity<ApiResponse<String, Void>> ask(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody String prompt) throws KarthiException;

	// The same answer as a stream of pieces, passed on as the BSS writes them. A refusal answers the usual envelope.
	@PostMapping(value = WealthConstants.AI_CHAT_STREAM, consumes = "text/plain")
	ResponseEntity<StreamingResponseBody> stream(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody String prompt) throws KarthiException;
}
