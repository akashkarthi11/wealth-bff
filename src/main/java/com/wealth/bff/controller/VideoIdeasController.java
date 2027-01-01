package com.wealth.bff.controller;

import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.constants.WealthConstants;
import com.wealth.bff.contract.IfVideoIdeasContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.videoideas.AiCallResultDto;
import com.wealth.common.model.dto.videoideas.AiKeyDto;
import com.wealth.common.model.dto.videoideas.AiKeysDto;
import com.wealth.common.model.dto.videoideas.VideoChannelConnectDto;
import com.wealth.common.model.dto.videoideas.VideoChannelDto;
import com.wealth.common.model.dto.videoideas.VideoChannelsDto;
import com.wealth.common.model.dto.videoideas.VideoGuideDto;
import com.wealth.common.model.dto.videoideas.VideoGuidesDto;
import com.wealth.common.model.dto.videoideas.VideoIdeaDecisionDto;
import com.wealth.common.model.dto.videoideas.VideoIdeaDto;
import com.wealth.common.model.dto.videoideas.VideoIdeasDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class VideoIdeasController extends WealthBaseController implements IfVideoIdeasContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(VideoIdeasController.class);

	private static final Set<String> GUIDE_KINDS = Set.of("restrictions", "creator", "seo", "viewer_test", "lessons", "cartoon");

	private final WealthFeignClient feignClient;

	public VideoIdeasController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<VideoIdeasDto, Void>> view(String authorization, String channelId, VideoChannelDto channel) throws KarthiException {
		LOGGER.info("Entering video ideas view BFF");
		return handleResponse(feignClient.videoIdeasView(authorization, RequestHeaderUtil.getIp(), channel(channelId, channel)));
	}

	@Override
	public ResponseEntity<ApiResponse<VideoIdeasDto, Void>> gather(String authorization, String channelId, VideoChannelDto channel) throws KarthiException {
		LOGGER.info("Entering video ideas gather BFF");
		return handleResponse(feignClient.videoIdeasGather(authorization, RequestHeaderUtil.getIp(), channel(channelId, channel)));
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

	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> channels(String authorization) throws KarthiException {
		LOGGER.info("Entering video channels list BFF");
		return handleResponse(feignClient.videoChannels(authorization, RequestHeaderUtil.getIp()));
	}

	// Edge check only: a name, and nothing longer than it can be stored. The BSS checks the values and that the channel is the caller's.
	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> saveChannel(String authorization, VideoChannelDto request) throws KarthiException {
		LOGGER.info("Entering video channel save BFF");
		if (request == null || !channelShaped(request.getId()) || request.getTitle() == null || request.getTitle().isBlank() || request.getTitle().length() > WealthConstants.VIDEO_CHANNEL_EDGE_TITLE_MAX
				|| longer(request.getTopic(), WealthConstants.VIDEO_CHANNEL_EDGE_TEXT_MAX) || longer(request.getDescriptionLine(), WealthConstants.VIDEO_CHANNEL_EDGE_TEXT_MAX)
				|| !timeShaped(request.getLongTime()) || !timeShaped(request.getShortTime()) || request.getLanguages().size() > WealthConstants.VIDEO_CHANNEL_EDGE_LIST_MAX
				|| request.getLongDays().size() > WealthConstants.VIDEO_CHANNEL_EDGE_LIST_MAX || request.getShortDays().size() > WealthConstants.VIDEO_CHANNEL_EDGE_LIST_MAX
				|| request.getSearchWords().size() > WealthConstants.VIDEO_CHANNEL_EDGE_WORDS_MAX
				|| request.getCountries().size() > WealthConstants.VIDEO_CHANNEL_EDGE_LIST_MAX || request.getCountries().stream().anyMatch(code -> code == null || code.length() != 2)
				|| request.getSearchWords().stream().anyMatch(word -> word == null || word.length() > WealthConstants.VIDEO_CHANNEL_EDGE_WORD_MAX)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.videoChannelSave(authorization, RequestHeaderUtil.getIp(), request));
	}

	// Edge check only: an id of the right length. The BSS checks that the channel is the caller's.
	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> checkChannelYoutube(String authorization, VideoChannelDto request) throws KarthiException {
		LOGGER.info("Entering video channel YouTube sign-in check BFF");
		return handleResponse(feignClient.videoChannelYoutubeCheck(authorization, RequestHeaderUtil.getIp(), named(request)));
	}

	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> forgetChannelYoutube(String authorization, VideoChannelDto request) throws KarthiException {
		LOGGER.info("Entering video channel YouTube sign-in forget BFF");
		return handleResponse(feignClient.videoChannelYoutubeForget(authorization, RequestHeaderUtil.getIp(), named(request)));
	}

	// Edge check only: an id of the right length. The BSS checks the channel and the name typed as the confirmation.
	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> removeChannel(String authorization, VideoChannelDto request) throws KarthiException {
		LOGGER.info("Entering video channel remove BFF");
		return handleResponse(feignClient.videoChannelRemove(authorization, RequestHeaderUtil.getIp(), named(request)));
	}

	// Edge check only: an id of the right length and a return address of a sane length. The BSS checks the channel and the address itself.
	@Override
	public ResponseEntity<ApiResponse<VideoChannelConnectDto, Void>> channelYoutubeConnectUrl(String authorization, VideoChannelConnectDto request) throws KarthiException {
		LOGGER.info("Entering video channel YouTube connect start BFF");
		return handleResponse(feignClient.videoChannelYoutubeConnectUrl(authorization, RequestHeaderUtil.getIp(), connectStart(request)));
	}

	// Edge check only: the code and the state are there and not oversized. Neither is logged.
	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> channelYoutubeConnectFinish(String authorization, VideoChannelConnectDto request) throws KarthiException {
		LOGGER.info("Entering video channel YouTube connect finish BFF");
		return handleResponse(feignClient.videoChannelYoutubeConnectFinish(authorization, RequestHeaderUtil.getIp(), connectBack(request)));
	}

	// The blog of a channel is connected the same way, with the same edge checks.
	@Override
	public ResponseEntity<ApiResponse<VideoChannelConnectDto, Void>> channelBlogConnectUrl(String authorization, VideoChannelConnectDto request) throws KarthiException {
		LOGGER.info("Entering video channel blog connect start BFF");
		return handleResponse(feignClient.videoChannelBlogConnectUrl(authorization, RequestHeaderUtil.getIp(), connectStart(request)));
	}

	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> channelBlogConnectFinish(String authorization, VideoChannelConnectDto request) throws KarthiException {
		LOGGER.info("Entering video channel blog connect finish BFF");
		return handleResponse(feignClient.videoChannelBlogConnectFinish(authorization, RequestHeaderUtil.getIp(), connectBack(request)));
	}

	// Edge check only: an id of the right length and, when a blog is named, a short id. The BSS checks the channel and the blog.
	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> setChannelBlog(String authorization, VideoChannelDto request) throws KarthiException {
		LOGGER.info("Entering video channel blog set BFF");
		if (named(request).getBlogId() != null && request.getBlogId().length() > WealthConstants.VIDEO_IDEAS_EDGE_BLOG_ID_MAX) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.videoChannelBlogSet(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> channelBlogs(String authorization, VideoChannelDto request) throws KarthiException {
		LOGGER.info("Entering video channel blog blogs BFF");
		return handleResponse(feignClient.videoChannelBlogBlogs(authorization, RequestHeaderUtil.getIp(), named(request)));
	}

	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> channelBlogPosts(String authorization, VideoChannelDto request) throws KarthiException {
		LOGGER.info("Entering video channel blog posts BFF");
		return handleResponse(feignClient.videoChannelBlogPosts(authorization, RequestHeaderUtil.getIp(), named(request)));
	}

	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> checkChannelBlog(String authorization, VideoChannelDto request) throws KarthiException {
		LOGGER.info("Entering video channel blog sign-in check BFF");
		return handleResponse(feignClient.videoChannelBlogCheck(authorization, RequestHeaderUtil.getIp(), named(request)));
	}

	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> forgetChannelBlog(String authorization, VideoChannelDto request) throws KarthiException {
		LOGGER.info("Entering video channel blog sign-in forget BFF");
		return handleResponse(feignClient.videoChannelBlogForget(authorization, RequestHeaderUtil.getIp(), named(request)));
	}

	@Override
	public ResponseEntity<ApiResponse<VideoChannelsDto, Void>> runChannelBlogSeo(String authorization, VideoChannelDto request) throws KarthiException {
		LOGGER.info("Entering video channel blog SEO run BFF");
		return handleResponse(feignClient.videoChannelBlogSeo(authorization, RequestHeaderUtil.getIp(), named(request)));
	}

	@Override
	public ResponseEntity<ApiResponse<AiKeysDto, Void>> aiKeys(String authorization) throws KarthiException {
		LOGGER.info("Entering video AI keys list BFF");
		return handleResponse(feignClient.videoAiKeys(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<AiCallResultDto, Void>> renderLaptops(String authorization) throws KarthiException {
		return handleResponse(feignClient.renderLaptops(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<AiCallResultDto, Void>> createRenderLaptop(String authorization, AiKeyDto request) throws KarthiException {
		if (request == null || request.getName() == null || request.getName().isBlank() || request.getName().length() > WealthConstants.AI_KEY_EDGE_NAME_MAX) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.renderLaptopCreate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<AiCallResultDto, Void>> revokeRenderLaptop(String authorization, AiKeyDto request) throws KarthiException {
		if (request == null || request.getId() == null || request.getId().length() != WealthConstants.VIDEO_IDEAS_EDGE_ID_LENGTH) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.renderLaptopRevoke(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<AiCallResultDto, Void>> characters(String authorization, com.wealth.common.model.dto.videoideas.AiCallRequestDto request) throws KarthiException {
		if (request == null || request.getCall() == null || !request.getCall().matches("[a-z-]{1,20}")) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.videoCharacters(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<AiCallResultDto, Void>> renderCloud(String authorization, com.wealth.common.model.dto.videoideas.AiCallRequestDto request) throws KarthiException {
		if (request == null || request.getCall() == null || !request.getCall().matches("[a-z-]{1,20}")) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.renderCloud(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<AiCallResultDto, Void>> removeRenderLaptop(String authorization, AiKeyDto request) throws KarthiException {
		if (request == null || request.getId() == null || request.getId().length() != WealthConstants.VIDEO_IDEAS_EDGE_ID_LENGTH) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.renderLaptopRemove(authorization, RequestHeaderUtil.getIp(), request));
	}

	// Edge check only: a name, and at most ten channels, each as long as an id. The BSS checks that the channels are the caller's.
	@Override
	public ResponseEntity<ApiResponse<AiKeysDto, Void>> createAiKey(String authorization, AiKeyDto request) throws KarthiException {
		LOGGER.info("Entering video AI key create BFF");
		if (request == null || request.getName() == null || request.getName().isBlank() || request.getName().length() > WealthConstants.AI_KEY_EDGE_NAME_MAX
				|| request.getChannelIds().size() > WealthConstants.AI_KEY_EDGE_CHANNELS_MAX
				|| request.getChannelIds().stream().anyMatch(id -> id == null || id.length() != WealthConstants.VIDEO_IDEAS_EDGE_ID_LENGTH)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.videoAiKeyCreate(authorization, RequestHeaderUtil.getIp(), request));
	}

	// Edge check only: an id of the right length. The BSS checks that the key is the caller's.
	@Override
	public ResponseEntity<ApiResponse<AiKeysDto, Void>> revokeAiKey(String authorization, AiKeyDto request) throws KarthiException {
		LOGGER.info("Entering video AI key revoke BFF");
		if (request == null || request.getId() == null || request.getId().length() != WealthConstants.VIDEO_IDEAS_EDGE_ID_LENGTH) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.videoAiKeyRevoke(authorization, RequestHeaderUtil.getIp(), request));
	}

	// Edge check only: an id of the right length. The BSS checks that the key is the caller's.
	@Override
	public ResponseEntity<ApiResponse<AiKeysDto, Void>> removeAiKey(String authorization, AiKeyDto request) throws KarthiException {
		LOGGER.info("Entering video AI key remove BFF");
		if (request == null || request.getId() == null || request.getId().length() != WealthConstants.VIDEO_IDEAS_EDGE_ID_LENGTH) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.videoAiKeyRemove(authorization, RequestHeaderUtil.getIp(), request));
	}

	// Edge check only: no key (every key), or an id of the right length.
	@Override
	public ResponseEntity<ApiResponse<AiKeysDto, Void>> aiKeyCalls(String authorization, AiKeyDto request) throws KarthiException {
		LOGGER.info("Entering video AI key calls BFF");
		AiKeyDto asked = request == null ? new AiKeyDto() : request;
		if (!channelShaped(asked.getId())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.videoAiKeyCalls(authorization, RequestHeaderUtil.getIp(), asked));
	}

	// Edge check only: no channel (the first) or an id of the right length, and no kind or a known one.
	@Override
	public ResponseEntity<ApiResponse<VideoGuidesDto, Void>> guides(String authorization, VideoGuideDto request) throws KarthiException {
		LOGGER.info("Entering video guides view BFF");
		VideoGuideDto asked = request == null ? new VideoGuideDto() : request;
		if (!channelShaped(asked.getChannelId()) || (asked.getKind() != null && !asked.getKind().isBlank() && !GUIDE_KINDS.contains(asked.getKind()))) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.videoGuides(authorization, RequestHeaderUtil.getIp(), asked));
	}

	// Edge check only: a known kind and a text no longer than it can be stored. The BSS checks that the channel is the caller's.
	@Override
	public ResponseEntity<ApiResponse<VideoGuidesDto, Void>> saveGuide(String authorization, VideoGuideDto request) throws KarthiException {
		LOGGER.info("Entering video guide save BFF");
		if (!guideNamed(request) || request.getBody() == null || request.getBody().isBlank() || request.getBody().length() > WealthConstants.VIDEO_GUIDE_EDGE_BODY_MAX) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.videoGuideSave(authorization, RequestHeaderUtil.getIp(), request));
	}

	// Edge check only: a known kind and a version number.
	@Override
	public ResponseEntity<ApiResponse<VideoGuidesDto, Void>> restoreGuide(String authorization, VideoGuideDto request) throws KarthiException {
		LOGGER.info("Entering video guide restore BFF");
		if (!guideNamed(request) || request.getVersion() == null || request.getVersion() < 1) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.videoGuideRestore(authorization, RequestHeaderUtil.getIp(), request));
	}

	// A request that names one kind of guide of one channel (no channel = the first).
	private static boolean guideNamed(VideoGuideDto request) {
		return request != null && channelShaped(request.getChannelId()) && request.getKind() != null && GUIDE_KINDS.contains(request.getKind());
	}

	// The request when it names one channel; anything else is refused.
	private static VideoChannelDto named(VideoChannelDto request) {
		if (request == null || request.getId() == null || request.getId().length() != WealthConstants.VIDEO_IDEAS_EDGE_ID_LENGTH) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return request;
	}

	// A connect start: one channel and a return address of a sane length.
	private static VideoChannelConnectDto connectStart(VideoChannelConnectDto request) {
		if (request == null || request.getId() == null || request.getId().length() != WealthConstants.VIDEO_IDEAS_EDGE_ID_LENGTH || !sized(request.getRedirectUri(), WealthConstants.VIDEO_IDEAS_EDGE_REDIRECT_MAX)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return request;
	}

	// What Google sent back: the code, the state and the return address are there and not oversized.
	private static VideoChannelConnectDto connectBack(VideoChannelConnectDto request) {
		if (request == null || !sized(request.getCode(), WealthConstants.VIDEO_IDEAS_EDGE_CODE_MAX) || !sized(request.getState(), WealthConstants.VIDEO_IDEAS_EDGE_CODE_MAX)
				|| !sized(request.getRedirectUri(), WealthConstants.VIDEO_IDEAS_EDGE_REDIRECT_MAX)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return request;
	}

	// A text that is there and not longer than max.
	private static boolean sized(String text, int max) {
		return text != null && !text.isBlank() && text.length() <= max;
	}

	private static boolean longer(String text, int max) {
		return text != null && text.length() > max;
	}

	// A text as long as HH:mm.
	private static boolean timeShaped(String time) {
		return time != null && time.length() == WealthConstants.VIDEO_CHANNEL_EDGE_TIME_LENGTH;
	}

	// The channel asked for: in the address, else the id in the body (the web app sends a body only).
	// Edge check only: no channel (sent on as none), or a text as long as an id. The BSS checks that the channel is the caller's.
	private static String channel(String asked, VideoChannelDto body) {
		String channelId = (asked == null || asked.isBlank()) && body != null ? body.getId() : asked;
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
