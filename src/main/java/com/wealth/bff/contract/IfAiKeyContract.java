package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.videoideas.AiCallRequestDto;
import com.wealth.common.model.dto.videoideas.AiCallResultDto;

// The one call an AI makes with its key. Public (the interceptor lets the /ai-key prefix through): the key is in the body, never in an address.
public interface IfAiKeyContract {

	@PostMapping(WealthConstants.AI_KEY_CALL)
	ResponseEntity<ApiResponse<AiCallResultDto, Void>> call(@RequestBody(required = false) AiCallRequestDto request) throws KarthiException;

	// The call a render laptop makes with its key.
	@PostMapping(WealthConstants.RENDER_KEY_CALL)
	ResponseEntity<ApiResponse<AiCallResultDto, Void>> render(@RequestBody(required = false) AiCallRequestDto request) throws KarthiException;
}
