package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.claudework.ClaudeWorkAddRequestDto;
import com.wealth.common.model.dto.claudework.ClaudeWorkResultDto;

// Admin only: a signed-in call; the menu check is in the BSS.
public interface IfClaudeWorkContract {

	@PostMapping(WealthConstants.CLAUDE_WORK_LIST)
	ResponseEntity<ApiResponse<ClaudeWorkResultDto, Void>> list(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.CLAUDE_WORK_ADD)
	ResponseEntity<ApiResponse<ClaudeWorkResultDto.Item, Void>> add(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody ClaudeWorkAddRequestDto request)
			throws KarthiException;
}
