package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.constants.WealthConstants;
import com.wealth.bff.contract.IfVideoIdeasContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.videoideas.VideoIdeaDecisionDto;
import com.wealth.common.model.dto.videoideas.VideoIdeaDto;
import com.wealth.common.model.dto.videoideas.VideoIdeasDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class VideoIdeasController extends WealthBaseController implements IfVideoIdeasContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(VideoIdeasController.class);

	private final WealthFeignClient feignClient;

	public VideoIdeasController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<VideoIdeasDto, Void>> view(String authorization, String channelId) throws KarthiException {
		LOGGER.info("Entering video ideas view BFF");
		return handleResponse(feignClient.videoIdeasView(authorization, RequestHeaderUtil.getIp(), channel(channelId)));
	}

	@Override
	public ResponseEntity<ApiResponse<VideoIdeasDto, Void>> gather(String authorization, String channelId) throws KarthiException {
		LOGGER.info("Entering video ideas gather BFF");
		return handleResponse(feignClient.videoIdeasGather(authorization, RequestHeaderUtil.getIp(), channel(channelId)));
	}

	// Edge check only: the shape. The BSS checks the idea and the decision.
	@Override
	public ResponseEntity<ApiResponse<VideoIdeasDto, Void>> decide(String authorization, VideoIdeaDecisionDto request) throws KarthiException {
		LOGGER.info("Entering video ideas decide BFF");
		if (request == null || request.getId() == null || request.getId().length() != WealthConstants.VIDEO_IDEAS_EDGE_ID_LENGTH || request.getDecision() == null || request.getDecision().isBlank()
				|| request.getDecision().length() > WealthConstants.VIDEO_IDEAS_EDGE_DECISION_MAX || !dayShaped(request.getPlannedOn())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.videoIdeasDecide(authorization, RequestHeaderUtil.getIp(), request));
	}

	// Edge check only: a title, and no text longer than its column. The BSS checks the day and the rest.
	@Override
	public ResponseEntity<ApiResponse<VideoIdeasDto, Void>> add(String authorization, VideoIdeaDto request) throws KarthiException {
		LOGGER.info("Entering video ideas add BFF");
		if (request == null || request.getTitle() == null || request.getTitle().isBlank() || request.getTitle().length() > WealthConstants.VIDEO_IDEAS_EDGE_TITLE_MAX
				|| (request.getAngle() != null && request.getAngle().length() > WealthConstants.VIDEO_IDEAS_EDGE_ANGLE_MAX)
				|| (request.getFormat() != null && request.getFormat().length() > WealthConstants.VIDEO_IDEAS_EDGE_DECISION_MAX) || !dayShaped(request.getPlannedOn()) || !channelShaped(request.getChannelId())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.videoIdeasAdd(authorization, RequestHeaderUtil.getIp(), request));
	}

	// Edge check only: no channel (sent on as none), or a text as long as an id. The BSS checks that the channel is the caller's.
	private static String channel(String channelId) {
		if (!channelShaped(channelId)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return channelId == null || channelId.isBlank() ? null : channelId;
	}

	private static boolean channelShaped(String channelId) {
		return channelId == null || channelId.isBlank() || channelId.length() == WealthConstants.VIDEO_IDEAS_EDGE_ID_LENGTH;
	}

	// No day, or a text as long as yyyy-MM-dd.
	private static boolean dayShaped(String day) {
		return day == null || day.isBlank() || day.length() == WealthConstants.VIDEO_IDEAS_EDGE_DAY_LENGTH;
	}
}
