package com.wealth.bff.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.constants.WealthConstants;
import com.wealth.bff.contract.IfBlogContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.blog.BlogPostDto;
import com.wealth.common.model.dto.blog.BlogPostRequestDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class BlogController extends WealthBaseController implements IfBlogContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(BlogController.class);

	private final WealthFeignClient feignClient;

	public BlogController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<List<BlogPostDto>, Void>> view(String authorization) throws KarthiException {
		LOGGER.info("Entering blog view BFF");
		return handleResponse(feignClient.blogView(authorization, RequestHeaderUtil.getIp()));
	}

	// Edge check only: a short name is given and is not too long, and a channel named with it has an id's length. The BSS looks it up.
	@Override
	public ResponseEntity<ApiResponse<BlogPostDto, Void>> post(String authorization, BlogPostRequestDto request) throws KarthiException {
		LOGGER.info("Entering blog post BFF");
		if (request == null || request.getSlug() == null || request.getSlug().isBlank() || request.getSlug().length() > WealthConstants.BLOG_EDGE_SLUG_MAX
				|| request.getChannelId() != null && !request.getChannelId().isEmpty() && request.getChannelId().length() != WealthConstants.VIDEO_IDEAS_EDGE_ID_LENGTH) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.blogPost(authorization, RequestHeaderUtil.getIp(), request));
	}
}
