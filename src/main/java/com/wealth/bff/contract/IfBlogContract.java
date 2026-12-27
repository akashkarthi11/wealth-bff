package com.wealth.bff.contract;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.blog.BlogPostDto;
import com.wealth.common.model.dto.blog.BlogPostRequestDto;

// The Rupee Basics blog inside the app. Admin only: the BSS checks the caller's role.
@RequestMapping(WealthConstants.BLOG_BASE)
public interface IfBlogContract {

	@PostMapping(WealthConstants.BLOG_VIEW)
	ResponseEntity<ApiResponse<List<BlogPostDto>, Void>> view(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.BLOG_POST)
	ResponseEntity<ApiResponse<BlogPostDto, Void>> post(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody BlogPostRequestDto request) throws KarthiException;
}
