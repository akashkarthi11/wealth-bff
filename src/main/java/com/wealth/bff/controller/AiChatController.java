package com.wealth.bff.controller;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.wealth.bff.client.BssEndpoint;
import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.constants.WealthConstants;
import com.wealth.bff.contract.IfAiChatContract;
import com.wealth.bff.validator.AiChatValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.aichat.AiChatRequestDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class AiChatController extends WealthBaseController implements IfAiChatContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(AiChatController.class);
	private static final HttpClient STREAM_CLIENT = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(WealthConstants.AI_CHAT_STREAM_CONNECT_SECONDS)).build();

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private final WealthFeignClient feignClient;
	private final BssEndpoint bssEndpoint;

	public AiChatController(WealthFeignClient feignClient, BssEndpoint bssEndpoint) {
		this.feignClient = feignClient;
		this.bssEndpoint = bssEndpoint;
	}

	@Override
	public ResponseEntity<ApiResponse<String, Void>> ask(String authorization, AiChatRequestDto request) throws KarthiException {
		LOGGER.info("Entering ai chat ask BFF");
		AiChatValidator.validate(request);
		return handleResponse(feignClient.aiChatAsk(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<StreamingResponseBody> stream(String authorization, AiChatRequestDto request) throws KarthiException {
		LOGGER.info("Entering ai chat stream BFF");
		AiChatValidator.validate(request);
		HttpRequest bssRequest = HttpRequest.newBuilder(URI.create(bssEndpoint.current() + WealthConstants.BSS_AI_CHAT_BASE + WealthConstants.AI_CHAT_STREAM))
				.timeout(Duration.ofSeconds(WealthConstants.AI_CHAT_STREAM_WAIT_SECONDS))
				.header(WealthConstants.HEADER_AUTHORIZATION, authorization).header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(json(request))).build();
		HttpResponse<InputStream> upstream;
		try {
			upstream = STREAM_CLIENT.send(bssRequest, HttpResponse.BodyHandlers.ofInputStream());
		} catch (IOException ex) {
			LOGGER.warn("ai chat stream BSS not reachable " + ex.getClass().getSimpleName());
			throw new KarthiException(BaseError.GENERIC_EXCEPTION);
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new KarthiException(BaseError.GENERIC_EXCEPTION);
		}
		StreamingResponseBody body = out -> {
			try (InputStream in = upstream.body()) {
				byte[] buffer = new byte[1024];
				int read;
				while ((read = in.read(buffer)) != -1) {
					out.write(buffer, 0, read);
					out.flush();
				}
			}
		};
		String type = upstream.headers().firstValue("Content-Type").orElse("application/json");
		return ResponseEntity.status(HttpStatus.valueOf(upstream.statusCode())).header("Content-Type", type).header("Cache-Control", "no-cache, no-transform")
				.body(body);
	}

	private static String json(AiChatRequestDto request) {
		try {
			return MAPPER.writeValueAsString(request);
		} catch (JsonProcessingException ex) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}
}
