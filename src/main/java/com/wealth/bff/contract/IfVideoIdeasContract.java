package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.videoideas.VideoIdeaDecisionDto;
import com.wealth.common.model.dto.videoideas.VideoIdeaDto;
import com.wealth.common.model.dto.videoideas.VideoIdeasDto;

// Video ideas for the owner's explainer channel. Admin only: the BSS checks the caller's role.
@RequestMapping(WealthConstants.VIDEO_IDEAS_BASE)
public interface IfVideoIdeasContract {

	@PostMapping(WealthConstants.VIDEO_IDEAS_VIEW)
	ResponseEntity<ApiResponse<VideoIdeasDto, Void>> view(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_GATHER)
	ResponseEntity<ApiResponse<VideoIdeasDto, Void>> gather(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_DECIDE)
	ResponseEntity<ApiResponse<VideoIdeasDto, Void>> decide(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoIdeaDecisionDto request) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_ADD)
	ResponseEntity<ApiResponse<VideoIdeasDto, Void>> add(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoIdeaDto request) throws KarthiException;
}
