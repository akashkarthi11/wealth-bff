package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.blog.BlogPostDto;
import com.wealth.common.model.dto.blog.BlogPostRequestDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class BlogControllerTest {

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	private static BlogPostRequestDto slug(String slug) {
		BlogPostRequestDto request = new BlogPostRequestDto();
		request.setSlug(slug);
		return request;
	}

	@Test
	void theListAndOnePostAreForwardedWithTheCallersTokenAndAddress() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		RequestHeaderUtil.setIp("203.0.113.5");
		ApiResponse<List<BlogPostDto>, Void> list = new ApiResponse<>();
		ApiResponse<BlogPostDto, Void> one = new ApiResponse<>();
		BlogPostRequestDto request = slug("sip-5000-for-20-years");
		when(feign.blogView("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(list));
		when(feign.blogPost("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(one));

		BlogController controller = new BlogController(feign);
		assertEquals(list, controller.view("Bearer t").getBody());
		assertEquals(one, controller.post("Bearer t", request).getBody());
	}

	@Test
	void aMissingOrTooLongShortNameNeverReachesTheBss() {
		WealthFeignClient feign = mock(WealthFeignClient.class);
		BlogController controller = new BlogController(feign);
		assertThrows(KarthiException.class, () -> controller.post("Bearer t", null));
		assertThrows(KarthiException.class, () -> controller.post("Bearer t", slug(null)));
		assertThrows(KarthiException.class, () -> controller.post("Bearer t", slug(" ")));
		assertThrows(KarthiException.class, () -> controller.post("Bearer t", slug("x".repeat(101))));
		verifyNoInteractions(feign);
	}
}
