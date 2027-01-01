package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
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

class VideoIdeasControllerTest {

	private static final String ID = "11111111-1111-1111-1111-111111111111";

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	private static VideoIdeaDecisionDto decision(String id, String what) {
		VideoIdeaDecisionDto request = new VideoIdeaDecisionDto();
		request.setId(id);
		request.setDecision(what);
		return request;
	}

	@Test
	void viewAndGatherAreForwardedWithTheCallersTokenAndAddress() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<VideoIdeasDto, Void> body = new ApiResponse<>();
		when(feign.videoIdeasView("Bearer t", "203.0.113.5", null)).thenReturn(ResponseEntity.ok(body));
		when(feign.videoIdeasGather("Bearer t", "203.0.113.5", null)).thenReturn(ResponseEntity.ok(body));

		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(body, controller.view("Bearer t", null, null).getBody());
		assertEquals(body, controller.gather("Bearer t", " ", null).getBody());
	}

	@Test
	void theChannelAskedForGoesOnAndAMisshapenOneIsRefused() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<VideoIdeasDto, Void> body = new ApiResponse<>();
		when(feign.videoIdeasView("Bearer t", "203.0.113.5", ID)).thenReturn(ResponseEntity.ok(body));
		when(feign.videoIdeasGather("Bearer t", "203.0.113.5", ID)).thenReturn(ResponseEntity.ok(body));

		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(body, controller.view("Bearer t", ID, null).getBody());
		assertEquals(body, controller.gather("Bearer t", ID, null).getBody());
		assertThrows(KarthiException.class, () -> controller.view("Bearer t", "not-an-id", null));
		assertThrows(KarthiException.class, () -> controller.gather("Bearer t", ID + "x", null));
		// The web app sends the channel in the body.
		assertEquals(body, controller.view("Bearer t", null, channel(ID)).getBody());
		assertThrows(KarthiException.class, () -> controller.gather("Bearer t", null, channel("short")));
		VideoIdeaDto own = new VideoIdeaDto();
		own.setTitle("My idea");
		own.setChannelId("not-an-id");
		assertThrows(KarthiException.class, () -> controller.add("Bearer t", own));
	}

	private static VideoChannelDto channel(String id) {
		VideoChannelDto request = new VideoChannelDto();
		request.setId(id);
		request.setTitle("Tamil Kitchen");
		request.setLongTime("17:00");
		request.setShortTime("18:00");
		return request;
	}

	@Test
	void theChannelListAndAWellShapedSaveAreForwarded() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<VideoChannelsDto, Void> body = new ApiResponse<>();
		VideoChannelDto fresh = channel(null);
		VideoChannelDto mine = channel(ID);
		when(feign.videoChannels("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));
		when(feign.videoChannelSave("Bearer t", "203.0.113.5", fresh)).thenReturn(ResponseEntity.ok(body));
		when(feign.videoChannelSave("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(body));
		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(body, controller.channels("Bearer t").getBody());
		assertEquals(body, controller.saveChannel("Bearer t", fresh).getBody());
		assertEquals(body, controller.saveChannel("Bearer t", mine).getBody());
	}

	@Test
	void aConnectStartNeedsOneChannelAndAReturnAddress() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<VideoChannelConnectDto, Void> page = new ApiResponse<>();
		VideoChannelConnectDto mine = connect(ID, "https://app.example/my-connections/gmail/callback", null, null);
		when(feign.videoChannelYoutubeConnectUrl("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(page));
		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(page, controller.channelYoutubeConnectUrl("Bearer t", mine).getBody());
		for (VideoChannelConnectDto bad : java.util.Arrays.asList(null, connect(null, "https://app.example/x", null, null), connect("short", "https://app.example/x", null, null), connect(ID, null, null, null),
				connect(ID, " ", null, null), connect(ID, "https://app.example/" + "x".repeat(300), null, null))) {
			assertThrows(KarthiException.class, () -> controller.channelYoutubeConnectUrl("Bearer t", bad));
		}
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).videoChannelYoutubeConnectUrl(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
	}

	@Test
	void aConnectFinishNeedsTheCodeTheStateAndTheReturnAddress() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<VideoChannelsDto, Void> done = new ApiResponse<>();
		String address = "https://app.example/my-connections/gmail/callback";
		VideoChannelConnectDto back = connect(null, address, "made-up-code", "yt.made-up-state");
		when(feign.videoChannelYoutubeConnectFinish("Bearer t", "203.0.113.5", back)).thenReturn(ResponseEntity.ok(done));
		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(done, controller.channelYoutubeConnectFinish("Bearer t", back).getBody());
		for (VideoChannelConnectDto bad : java.util.Arrays.asList(null, connect(null, address, null, "yt.s"), connect(null, address, " ", "yt.s"), connect(null, address, "c", null), connect(null, address, "c", ""),
				connect(null, null, "c", "yt.s"), connect(null, address, "c".repeat(2001), "yt.s"), connect(null, address, "c", "s".repeat(2001)))) {
			assertThrows(KarthiException.class, () -> controller.channelYoutubeConnectFinish("Bearer t", bad));
		}
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).videoChannelYoutubeConnectFinish(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
	}

	private static VideoChannelConnectDto connect(String id, String redirectUri, String code, String state) {
		VideoChannelConnectDto request = new VideoChannelConnectDto();
		request.setId(id);
		request.setRedirectUri(redirectUri);
		request.setCode(code);
		request.setState(state);
		return request;
	}

	@Test
	void aChannelRemoveIsPassedOnWithTheNameAndNeedsOneChannel() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<VideoChannelsDto, Void> removed = new ApiResponse<>();
		VideoChannelDto mine = new VideoChannelDto();
		mine.setId(ID);
		mine.setTitle("Tamil Kitchen");
		when(feign.videoChannelRemove("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(removed));
		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(removed, controller.removeChannel("Bearer t", mine).getBody());
		VideoChannelDto none = new VideoChannelDto();
		none.setTitle("Tamil Kitchen");
		VideoChannelDto badId = new VideoChannelDto();
		badId.setId("short");
		for (VideoChannelDto bad : java.util.Arrays.asList(null, none, badId)) {
			assertThrows(KarthiException.class, () -> controller.removeChannel("Bearer t", bad));
		}
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).videoChannelRemove(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
	}

	@Test
	void aSigninCheckAndForgetNeedOneChannel() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<VideoChannelsDto, Void> checked = new ApiResponse<>();
		ApiResponse<VideoChannelsDto, Void> forgotten = new ApiResponse<>();
		VideoChannelDto mine = new VideoChannelDto();
		mine.setId(ID);
		when(feign.videoChannelYoutubeCheck("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(checked));
		when(feign.videoChannelYoutubeForget("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(forgotten));
		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(checked, controller.checkChannelYoutube("Bearer t", mine).getBody());
		assertEquals(forgotten, controller.forgetChannelYoutube("Bearer t", mine).getBody());
		VideoChannelDto none = new VideoChannelDto();
		VideoChannelDto badId = new VideoChannelDto();
		badId.setId("short");
		for (VideoChannelDto bad : java.util.Arrays.asList(null, none, badId)) {
			assertThrows(KarthiException.class, () -> controller.checkChannelYoutube("Bearer t", bad));
			assertThrows(KarthiException.class, () -> controller.forgetChannelYoutube("Bearer t", bad));
		}
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).videoChannelYoutubeCheck(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).videoChannelYoutubeForget(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
	}

	@Test
	void theBlogCallsNeedOneChannelAndPassThrough() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<VideoChannelsDto, Void> list = new ApiResponse<>();
		ApiResponse<VideoChannelConnectDto, Void> page = new ApiResponse<>();
		String address = "https://app.example/my-connections/gmail/callback";
		VideoChannelDto mine = new VideoChannelDto();
		mine.setId(ID);
		mine.setBlogId("1234567890");
		VideoChannelConnectDto start = connect(ID, address, null, null);
		VideoChannelConnectDto back = connect(null, address, "made-up-code", "blog.made-up-state");
		when(feign.videoChannelBlogConnectUrl("Bearer t", "203.0.113.5", start)).thenReturn(ResponseEntity.ok(page));
		when(feign.videoChannelBlogConnectFinish("Bearer t", "203.0.113.5", back)).thenReturn(ResponseEntity.ok(list));
		when(feign.videoChannelBlogSet("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(list));
		when(feign.videoChannelBlogBlogs("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(list));
		when(feign.videoChannelBlogPosts("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(list));
		when(feign.videoChannelBlogCheck("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(list));
		when(feign.videoChannelBlogForget("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(list));
		when(feign.videoChannelBlogSeo("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(list));
		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(page, controller.channelBlogConnectUrl("Bearer t", start).getBody());
		assertEquals(list, controller.channelBlogConnectFinish("Bearer t", back).getBody());
		assertEquals(list, controller.setChannelBlog("Bearer t", mine).getBody());
		assertEquals(list, controller.channelBlogs("Bearer t", mine).getBody());
		assertEquals(list, controller.channelBlogPosts("Bearer t", mine).getBody());
		assertEquals(list, controller.checkChannelBlog("Bearer t", mine).getBody());
		assertEquals(list, controller.forgetChannelBlog("Bearer t", mine).getBody());
		assertEquals(list, controller.runChannelBlogSeo("Bearer t", mine).getBody());
		VideoChannelDto badId = new VideoChannelDto();
		badId.setId("short");
		VideoChannelDto longBlog = new VideoChannelDto();
		longBlog.setId(ID);
		longBlog.setBlogId("1".repeat(31));
		for (VideoChannelDto bad : java.util.Arrays.asList(null, new VideoChannelDto(), badId)) {
			assertThrows(KarthiException.class, () -> controller.setChannelBlog("Bearer t", bad));
			assertThrows(KarthiException.class, () -> controller.channelBlogs("Bearer t", bad));
			assertThrows(KarthiException.class, () -> controller.channelBlogPosts("Bearer t", bad));
			assertThrows(KarthiException.class, () -> controller.checkChannelBlog("Bearer t", bad));
			assertThrows(KarthiException.class, () -> controller.forgetChannelBlog("Bearer t", bad));
			assertThrows(KarthiException.class, () -> controller.runChannelBlogSeo("Bearer t", bad));
		}
		assertThrows(KarthiException.class, () -> controller.setChannelBlog("Bearer t", longBlog));
		assertThrows(KarthiException.class, () -> controller.channelBlogConnectUrl("Bearer t", connect(ID, null, null, null)));
		assertThrows(KarthiException.class, () -> controller.channelBlogConnectFinish("Bearer t", connect(null, address, "c", null)));
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).videoChannelBlogSet(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).videoChannelBlogConnectUrl(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).videoChannelBlogConnectFinish(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
	}

	@Test
	void aBadlyShapedChannelNeverReachesTheBss() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		VideoIdeasController controller = new VideoIdeasController(feign);
		VideoChannelDto noName = channel(null);
		noName.setTitle(" ");
		VideoChannelDto longName = channel(null);
		longName.setTitle("x".repeat(81));
		VideoChannelDto badId = channel("short");
		VideoChannelDto noTime = channel(null);
		noTime.setLongTime(null);
		VideoChannelDto longWord = channel(null);
		longWord.setSearchWords(java.util.List.of("x".repeat(61)));
		VideoChannelDto longLine = channel(null);
		longLine.setDescriptionLine("x".repeat(201));
		for (VideoChannelDto bad : java.util.Arrays.asList(null, noName, longName, badId, noTime, longWord, longLine)) {
			assertThrows(KarthiException.class, () -> controller.saveChannel("Bearer t", bad));
		}
		verifyNoInteractions(feign);
	}

	@Test
	void aWellShapedDecisionIsForwarded() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		VideoIdeaDecisionDto request = decision(ID, "approve");
		ApiResponse<VideoIdeasDto, Void> body = new ApiResponse<>();
		when(feign.videoIdeasDecide("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, new VideoIdeasController(feign).decide("Bearer t", request).getBody());
	}

	@Test
	void aBadlyShapedDecisionNeverReachesTheBss() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		VideoIdeasController controller = new VideoIdeasController(feign);
		assertThrows(KarthiException.class, () -> controller.decide("Bearer t", null));
		assertThrows(KarthiException.class, () -> controller.decide("Bearer t", decision("short", "approve")));
		assertThrows(KarthiException.class, () -> controller.decide("Bearer t", decision(ID, null)));
		assertThrows(KarthiException.class, () -> controller.decide("Bearer t", decision(ID, " ")));
		assertThrows(KarthiException.class, () -> controller.decide("Bearer t", decision(ID, "x".repeat(11))));
		VideoIdeaDecisionDto badDay = decision(ID, "plan");
		badDay.setPlannedOn("31 Dec");
		assertThrows(KarthiException.class, () -> controller.decide("Bearer t", badDay));
		verifyNoInteractions(feign);
	}

	private static VideoIdeaDto own(String title, String angle, String format, String plannedOn) {
		VideoIdeaDto request = new VideoIdeaDto();
		request.setTitle(title);
		request.setAngle(angle);
		request.setFormat(format);
		request.setPlannedOn(plannedOn);
		return request;
	}

	@Test
	void anOwnIdeaAndAMoveToAnotherDayAreForwarded() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<VideoIdeasDto, Void> body = new ApiResponse<>();
		VideoIdeaDto idea = own("x".repeat(100), "y".repeat(400), "short", "2026-12-31");
		VideoIdeaDto bare = own("Only a title", null, null, null);
		VideoIdeaDecisionDto move = decision(ID, "plan");
		move.setPlannedOn("2026-12-31");
		when(feign.videoIdeasAdd("Bearer t", "203.0.113.5", idea)).thenReturn(ResponseEntity.ok(body));
		when(feign.videoIdeasAdd("Bearer t", "203.0.113.5", bare)).thenReturn(ResponseEntity.ok(body));
		when(feign.videoIdeasDecide("Bearer t", "203.0.113.5", move)).thenReturn(ResponseEntity.ok(body));

		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(body, controller.add("Bearer t", idea).getBody());
		assertEquals(body, controller.add("Bearer t", bare).getBody());
		assertEquals(body, controller.decide("Bearer t", move).getBody());
	}

	// The BFF reads the BSS answer into the shared classes and writes it out again: a field they do not know would be lost on the way.
	@Test
	void theTrendTheBssSendsIsStillThereAfterTheBffReadsAndWritesIt() throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		String fromBss = "{\"agentReady\":true,\"youtubeReady\":true,\"ideas\":[{\"title\":\"The last date for a late tax return\",\"trend\":{\"level\":\"high\",\"score\":5,"
				+ "\"videoData\":true,\"stories\":38,\"storyDays\":2,\"topStories\":1,\"search\":\"itr deadline\",\"deadlineDays\":6,\"videos7\":12,\"views7\":420000,\"videos30\":30,"
				+ "\"bigChannels30\":3,\"topVideoTitle\":\"A video\",\"topVideoChannel\":\"A channel\",\"topVideoUrl\":\"https://www.youtube.com/watch?v=abcdefghijk\",\"topVideoViews\":90000,\"keywords\":[\"itr deadline\",\"belated return\"]},"
				+ "\"sources\":[{\"kind\":\"video\",\"title\":\"A video\",\"publisher\":\"A channel\",\"url\":\"https://www.youtube.com/watch?v=abcdefghijk\",\"date\":\"2026-12-23\",\"views\":90000}]},"
				+ "{\"title\":\"An older idea\"}]}";
		JsonNode out = mapper.readTree(mapper.writeValueAsString(mapper.readValue(fromBss, VideoIdeasDto.class)));

		assertTrue(out.path("youtubeReady").asBoolean());
		JsonNode trend = out.path("ideas").path(0).path("trend");
		assertEquals("high", trend.path("level").asText());
		assertEquals(5, trend.path("score").asInt());
		assertTrue(trend.path("videoData").asBoolean());
		assertEquals(38, trend.path("stories").asInt());
		assertEquals("itr deadline", trend.path("search").asText());
		assertEquals(6, trend.path("deadlineDays").asInt());
		assertEquals(420000L, trend.path("views7").asLong());
		assertEquals(3, trend.path("bigChannels30").asInt());
		assertEquals("https://www.youtube.com/watch?v=abcdefghijk", trend.path("topVideoUrl").asText());
		assertEquals("[\"itr deadline\",\"belated return\"]", trend.path("keywords").toString());
		assertEquals(90000L, out.path("ideas").path(0).path("sources").path(0).path("views").asLong());
		assertTrue(out.path("ideas").path(1).path("trend").isNull());
	}

	@Test
	void aBadlyShapedOwnIdeaNeverReachesTheBss() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		VideoIdeasController controller = new VideoIdeasController(feign);
		assertThrows(KarthiException.class, () -> controller.add("Bearer t", null));
		assertThrows(KarthiException.class, () -> controller.add("Bearer t", own(null, null, null, null)));
		assertThrows(KarthiException.class, () -> controller.add("Bearer t", own(" ", null, null, null)));
		assertThrows(KarthiException.class, () -> controller.add("Bearer t", own("x".repeat(101), null, null, null)));
		assertThrows(KarthiException.class, () -> controller.add("Bearer t", own("Mine", "y".repeat(401), null, null)));
		assertThrows(KarthiException.class, () -> controller.add("Bearer t", own("Mine", null, "x".repeat(11), null)));
		assertThrows(KarthiException.class, () -> controller.add("Bearer t", own("Mine", null, null, "31 Dec")));
		verifyNoInteractions(feign);
	}

	private static AiKeyDto key(String id, String name, String... channelIds) {
		AiKeyDto request = new AiKeyDto();
		request.setId(id);
		request.setName(name);
		request.setChannelIds(new java.util.ArrayList<>(java.util.Arrays.asList(channelIds)));
		return request;
	}

	private static VideoGuideDto guide(String channelId, String kind, String body, Integer version) {
		VideoGuideDto request = new VideoGuideDto();
		request.setChannelId(channelId);
		request.setKind(kind);
		request.setBody(body);
		request.setVersion(version);
		return request;
	}

	@Test
	void theAiKeysAreListedAndAWellShapedNewKeyIsForwarded() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<AiKeysDto, Void> list = new ApiResponse<>();
		ApiResponse<AiKeysDto, Void> made = new ApiResponse<>();
		ApiResponse<AiKeysDto, Void> madeForAll = new ApiResponse<>();
		AiKeyDto forOne = key(null, "Claude on the laptop", ID);
		AiKeyDto forAll = key(null, "x".repeat(40));
		when(feign.videoAiKeys("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(list));
		when(feign.videoAiKeyCreate("Bearer t", "203.0.113.5", forOne)).thenReturn(ResponseEntity.ok(made));
		when(feign.videoAiKeyCreate("Bearer t", "203.0.113.5", forAll)).thenReturn(ResponseEntity.ok(madeForAll));

		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(list, controller.aiKeys("Bearer t").getBody());
		assertEquals(made, controller.createAiKey("Bearer t", forOne).getBody());
		assertEquals(madeForAll, controller.createAiKey("Bearer t", forAll).getBody());
	}

	@Test
	void aBadlyShapedNewKeyNeverReachesTheBss() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		VideoIdeasController controller = new VideoIdeasController(feign);
		String[] eleven = java.util.Collections.nCopies(11, ID).toArray(new String[0]);
		assertThrows(KarthiException.class, () -> controller.createAiKey("Bearer t", null));
		assertThrows(KarthiException.class, () -> controller.createAiKey("Bearer t", key(null, null)));
		assertThrows(KarthiException.class, () -> controller.createAiKey("Bearer t", key(null, "  ")));
		assertThrows(KarthiException.class, () -> controller.createAiKey("Bearer t", key(null, "x".repeat(41))));
		assertThrows(KarthiException.class, () -> controller.createAiKey("Bearer t", key(null, "Claude", "not-an-id")));
		assertThrows(KarthiException.class, () -> controller.createAiKey("Bearer t", key(null, "Claude", ID, null)));
		assertThrows(KarthiException.class, () -> controller.createAiKey("Bearer t", key(null, "Claude", eleven)));
		verifyNoInteractions(feign);
	}

	@Test
	void removingAKeyNeedsItsId() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<AiKeysDto, Void> removed = new ApiResponse<>();
		AiKeyDto mine = key(ID, null);
		when(feign.videoAiKeyRemove("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(removed));

		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(removed, controller.removeAiKey("Bearer t", mine).getBody());
		for (AiKeyDto bad : java.util.Arrays.asList(null, key(null, "Claude"), key("short", null), key(ID + "x", null))) {
			assertThrows(KarthiException.class, () -> controller.removeAiKey("Bearer t", bad));
		}
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).videoAiKeyRemove(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.never()).videoAiKeyRevoke(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
	}

	@Test
	void cuttingAKeyNeedsItsIdAndTheCallsTakeOneKeyOrNone() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<AiKeysDto, Void> cut = new ApiResponse<>();
		ApiResponse<AiKeysDto, Void> calls = new ApiResponse<>();
		AiKeyDto mine = key(ID, null);
		when(feign.videoAiKeyRevoke("Bearer t", "203.0.113.5", mine)).thenReturn(ResponseEntity.ok(cut));
		when(feign.videoAiKeyCalls(org.mockito.ArgumentMatchers.eq("Bearer t"), org.mockito.ArgumentMatchers.eq("203.0.113.5"), org.mockito.ArgumentMatchers.any())).thenReturn(ResponseEntity.ok(calls));

		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(cut, controller.revokeAiKey("Bearer t", mine).getBody());
		for (AiKeyDto bad : java.util.Arrays.asList(null, key(null, "Claude"), key("short", null), key(ID + "x", null))) {
			assertThrows(KarthiException.class, () -> controller.revokeAiKey("Bearer t", bad));
		}
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).videoAiKeyRevoke(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());

		// No body = the calls of every key: an empty request goes on, never a null.
		assertEquals(calls, controller.aiKeyCalls("Bearer t", null).getBody());
		assertEquals(calls, controller.aiKeyCalls("Bearer t", mine).getBody());
		assertThrows(KarthiException.class, () -> controller.aiKeyCalls("Bearer t", key("short", null)));
		org.mockito.ArgumentCaptor<AiKeyDto> sent = org.mockito.ArgumentCaptor.forClass(AiKeyDto.class);
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(2)).videoAiKeyCalls(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), sent.capture());
		assertEquals(null, sent.getAllValues().get(0).getId());
		assertEquals(ID, sent.getAllValues().get(1).getId());
	}

	@Test
	void theGuidesOfAChannelAreAskedForWithAKnownKindOrNone() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<VideoGuidesDto, Void> body = new ApiResponse<>();
		when(feign.videoGuides(org.mockito.ArgumentMatchers.eq("Bearer t"), org.mockito.ArgumentMatchers.eq("203.0.113.5"), org.mockito.ArgumentMatchers.any())).thenReturn(ResponseEntity.ok(body));

		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(body, controller.guides("Bearer t", null).getBody());
		assertEquals(body, controller.guides("Bearer t", guide(ID, null, null, null)).getBody());
		assertEquals(body, controller.guides("Bearer t", guide(ID, "", null, null)).getBody());
		for (String kind : java.util.List.of("creator", "seo", "viewer_test", "lessons", "restrictions")) {
			assertEquals(body, controller.guides("Bearer t", guide(ID, kind, null, null)).getBody());
		}
		assertThrows(KarthiException.class, () -> controller.guides("Bearer t", guide("short", "seo", null, null)));
		assertThrows(KarthiException.class, () -> controller.guides("Bearer t", guide(ID, "money", null, null)));
		assertThrows(KarthiException.class, () -> controller.guides("Bearer t", guide(ID, "SEO", null, null)));
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(8)).videoGuides(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.notNull());
	}

	@Test
	void aGuideIsSavedWithATextAndPutBackWithAVersion() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<VideoGuidesDto, Void> saved = new ApiResponse<>();
		ApiResponse<VideoGuidesDto, Void> putBack = new ApiResponse<>();
		VideoGuideDto text = guide(ID, "seo", "x".repeat(60000), null);
		VideoGuideDto older = guide(ID, "lessons", null, 3);
		when(feign.videoGuideSave("Bearer t", "203.0.113.5", text)).thenReturn(ResponseEntity.ok(saved));
		when(feign.videoGuideRestore("Bearer t", "203.0.113.5", older)).thenReturn(ResponseEntity.ok(putBack));

		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(saved, controller.saveGuide("Bearer t", text).getBody());
		assertEquals(putBack, controller.restoreGuide("Bearer t", older).getBody());

		for (VideoGuideDto bad : java.util.Arrays.asList(null, guide(ID, null, "Text", null), guide(ID, "money", "Text", null), guide("short", "seo", "Text", null), guide(ID, "seo", null, null),
				guide(ID, "seo", "   ", null), guide(ID, "seo", "x".repeat(60001), null))) {
			assertThrows(KarthiException.class, () -> controller.saveGuide("Bearer t", bad));
		}
		for (VideoGuideDto bad : java.util.Arrays.asList(null, guide(ID, null, null, 1), guide(ID, "money", null, 1), guide("short", "seo", null, 1), guide(ID, "seo", null, null), guide(ID, "seo", null, 0))) {
			assertThrows(KarthiException.class, () -> controller.restoreGuide("Bearer t", bad));
		}
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).videoGuideSave(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).videoGuideRestore(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
	}

	@Test
	void anOnlineGraphicsCallGoesOnAndAMisshapenCallNameIsRefused() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<com.wealth.common.model.dto.videoideas.AiCallResultDto, Void> body = new ApiResponse<>();
		com.wealth.common.model.dto.videoideas.AiCallRequestDto view = new com.wealth.common.model.dto.videoideas.AiCallRequestDto();
		view.setCall("view");
		when(feign.renderCloud("Bearer t", "203.0.113.5", view)).thenReturn(ResponseEntity.ok(body));

		VideoIdeasController controller = new VideoIdeasController(feign);
		assertEquals(body, controller.renderCloud("Bearer t", view).getBody());
		com.wealth.common.model.dto.videoideas.AiCallRequestDto bad = new com.wealth.common.model.dto.videoideas.AiCallRequestDto();
		assertThrows(KarthiException.class, () -> controller.renderCloud("Bearer t", null));
		assertThrows(KarthiException.class, () -> controller.renderCloud("Bearer t", bad));
		bad.setCall("View Now");
		assertThrows(KarthiException.class, () -> controller.renderCloud("Bearer t", bad));
		org.mockito.Mockito.verify(feign, org.mockito.Mockito.times(1)).renderCloud(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
	}
}
