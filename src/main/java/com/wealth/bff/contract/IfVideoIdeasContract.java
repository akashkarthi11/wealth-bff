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

	// The id alone = what would go, nothing removed; the id and the channel's own title = the channel is removed for good.
	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_REMOVE)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> removeChannel(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelDto request) throws KarthiException;

	// Connect with Google for one channel: id and redirectUri in, Google's page out.
	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_YOUTUBE_CONNECT_URL)
	ResponseEntity<ApiResponse<VideoChannelConnectDto, Void>> channelYoutubeConnectUrl(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelConnectDto request) throws KarthiException;

	// What Google sent back: code, state and the same redirectUri.
	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_YOUTUBE_CONNECT_FINISH)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> channelYoutubeConnectFinish(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelConnectDto request) throws KarthiException;

	// A channel's own blog, connected the same way: id and redirectUri in, Google's page out; then code, state and redirectUri back.
	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_CONNECT_URL)
	ResponseEntity<ApiResponse<VideoChannelConnectDto, Void>> channelBlogConnectUrl(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelConnectDto request) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_CONNECT_FINISH)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> channelBlogConnectFinish(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelConnectDto request) throws KarthiException;

	// id with blogId = choose that blog; id without blogId = the switch as blogOn says.
	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_SET)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> setChannelBlog(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelDto request) throws KarthiException;

	// Only the id is read in these four.
	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_BLOGS)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> channelBlogs(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelDto request) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_POSTS)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> channelBlogPosts(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelDto request) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_CHECK)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> checkChannelBlog(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelDto request) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_FORGET)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> forgetChannelBlog(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelDto request) throws KarthiException;

	// Starts the app's own SEO run for the channel's blog now.
	@PostMapping(WealthConstants.VIDEO_IDEAS_CHANNEL_BLOG_SEO)
	ResponseEntity<ApiResponse<VideoChannelsDto, Void>> runChannelBlogSeo(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoChannelDto request) throws KarthiException;

	// The AI keys of the caller. The key itself comes back once, in the answer to a create.
	@PostMapping(WealthConstants.VIDEO_IDEAS_RENDER)
	ResponseEntity<ApiResponse<AiCallResultDto, Void>> renderLaptops(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_RENDER_CREATE)
	ResponseEntity<ApiResponse<AiCallResultDto, Void>> createRenderLaptop(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody(required = false) AiKeyDto request) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_RENDER_REVOKE)
	ResponseEntity<ApiResponse<AiCallResultDto, Void>> revokeRenderLaptop(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody(required = false) AiKeyDto request) throws KarthiException;

	// call: list, create, ref, send, approve, changes, takeback, delete, file or jobs; the BSS checks each.
	@PostMapping(WealthConstants.VIDEO_IDEAS_CHARACTERS)
	ResponseEntity<ApiResponse<AiCallResultDto, Void>> characters(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody(required = false) com.wealth.common.model.dto.videoideas.AiCallRequestDto request) throws KarthiException;

	// call: view, save, settings, test, stop or remove; the BSS checks each.
	@PostMapping(WealthConstants.VIDEO_IDEAS_RENDER_CLOUD)
	ResponseEntity<ApiResponse<AiCallResultDto, Void>> renderCloud(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody(required = false) com.wealth.common.model.dto.videoideas.AiCallRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_RENDER_REMOVE)
	ResponseEntity<ApiResponse<AiCallResultDto, Void>> removeRenderLaptop(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody(required = false) AiKeyDto request) throws KarthiException;

	@PostMapping(WealthConstants.VIDEO_IDEAS_AI_KEYS)
	ResponseEntity<ApiResponse<AiKeysDto, Void>> aiKeys(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	// name and channelIds are read (no channels = every channel of the caller).
	@PostMapping(WealthConstants.VIDEO_IDEAS_AI_KEY_CREATE)
	ResponseEntity<ApiResponse<AiKeysDto, Void>> createAiKey(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody AiKeyDto request) throws KarthiException;

	// Only the id is read. A cut key never works again.
	@PostMapping(WealthConstants.VIDEO_IDEAS_AI_KEY_REVOKE)
	ResponseEntity<ApiResponse<AiKeysDto, Void>> revokeAiKey(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody AiKeyDto request) throws KarthiException;

	// Only the id is read. The key goes for good, with the log of its calls.
	@PostMapping(WealthConstants.VIDEO_IDEAS_AI_KEY_REMOVE)
	ResponseEntity<ApiResponse<AiKeysDto, Void>> removeAiKey(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody AiKeyDto request) throws KarthiException;

	// What the AI did: the newest calls of one key (id), or of every key (no id).
	@PostMapping(WealthConstants.VIDEO_IDEAS_AI_KEY_CALLS)
	ResponseEntity<ApiResponse<AiKeysDto, Void>> aiKeyCalls(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody(required = false) AiKeyDto request) throws KarthiException;

	// The guides of one channel (channelId; none = the first), with the versions of the kind asked for.
	@PostMapping(WealthConstants.VIDEO_IDEAS_GUIDES)
	ResponseEntity<ApiResponse<VideoGuidesDto, Void>> guides(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody(required = false) VideoGuideDto request) throws KarthiException;

	// kind and body are read: the text becomes a new version.
	@PostMapping(WealthConstants.VIDEO_IDEAS_GUIDE_SAVE)
	ResponseEntity<ApiResponse<VideoGuidesDto, Void>> saveGuide(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoGuideDto request) throws KarthiException;

	// kind and version are read: that older version is saved again as the newest.
	@PostMapping(WealthConstants.VIDEO_IDEAS_GUIDE_RESTORE)
	ResponseEntity<ApiResponse<VideoGuidesDto, Void>> restoreGuide(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody VideoGuideDto request) throws KarthiException;
}
