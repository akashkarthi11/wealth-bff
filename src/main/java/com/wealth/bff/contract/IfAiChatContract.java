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
import com.wealth.common.model.dto.aichat.AiChatRequestDto;

// AI chat: a question and the last few messages in, the answer out, answered by the BSS. Any signed-in user.
@RequestMapping(WealthConstants.AI_CHAT_BASE)
public interface IfAiChatContract {

	@PostMapping(WealthConstants.AI_CHAT_ASK)
	ResponseEntity<ApiResponse<String, Void>> ask(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody AiChatRequestDto request) throws KarthiException;

	// The same answer as a stream of pieces, passed on as the BSS writes them. A refusal answers the usual envelope.
	@PostMapping(WealthConstants.AI_CHAT_STREAM)
	ResponseEntity<StreamingResponseBody> stream(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody AiChatRequestDto request) throws KarthiException;
}
