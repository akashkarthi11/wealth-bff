package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.videoideas.VideoChannelDto;
import com.wealth.common.model.dto.videoideas.VideoChannelsDto;
import com.wealth.common.model.dto.videoideas.VideoIdeaDecisionDto;
import com.wealth.common.model.dto.videoideas.VideoIdeaDto;
import com.wealth.common.model.dto.videoideas.VideoIdeasDto;

// Video ideas for one of the caller's channels (channelId, or the id of the channel in the body; none sent = the first). Admin only: the BSS checks the caller's role and the channel.
@RequestMapping(WealthConstants.VIDEO_IDEAS_BASE)
public interface IfVideoIdeasContract {

	@PostMapping(WealthConstants.VIDEO_IDEAS_VIEW)
	ResponseEntity<ApiResponse<VideoIdeasDto, Void>> view(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestParam(value = WealthConstants.VIDEO_IDEAS_CHANNEL_PARAM, required = false) String channelId,
			@RequestBody(required = false) VideoChannelDto channel) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_GATHER)
	ResponseEntity<ApiResponse<VideoIdeasDto, Void>> gather(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestParam(value = WealthConstants.VIDEO_IDEAS_CHANNEL_PARAM, required = false) String channelId,
			@RequestBody(required = false) VideoChannelDto channel) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_DECIDE)
	ResponseEntity<ApiResponse<VideoIdeasDto, Void>> decide(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoIdeaDecisionDto request) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_ADD)
	ResponseEntity<ApiResponse<VideoIdeasDto, Void>> add(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoIdeaDto request) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNELS)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> channels(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	// No id = a new channel; with an id = that channel's settings and its active mark.
	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_SAVE)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> saveChannel(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelDto request) throws KarthiException;

	// Only the id is read.
	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_YOUTUBE_CHECK)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> checkChannelYoutube(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelDto request) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_YOUTUBE_FORGET)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> forgetChannelYoutube(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelDto request) throws KarthiException;
}
