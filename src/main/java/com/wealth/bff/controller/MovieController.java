package com.wealth.bff.controller;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.wealth.bff.constants.WealthConstants;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfMovieContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.movie.MovieActionRequestDto;
import com.wealth.common.model.dto.movie.MovieDto;
import com.wealth.common.model.dto.movie.MovieListDto;
import com.wealth.common.model.dto.movie.MovieLinkRequestDto;
import com.wealth.common.model.dto.movie.MoviePartyControlRequestDto;
import com.wealth.common.model.dto.movie.MoviePartyCreateRequestDto;
import com.wealth.common.model.dto.movie.MoviePartyIdRequestDto;
import com.wealth.common.model.dto.movie.MoviePartySignalRequestDto;
import com.wealth.common.model.dto.movie.MoviePartyListDto;
import com.wealth.common.model.dto.movie.MoviePartyStateDto;
import com.wealth.common.model.dto.movie.MovieTicketDto;
import com.wealth.common.model.dto.movie.MovieTicketRequestDto;
import com.wealth.common.model.dto.movie.MovieUploadStartRequestDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class MovieController extends WealthBaseController implements IfMovieContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(MovieController.class);

	private final WealthFeignClient feignClient;
	private final String bssBase;

	public MovieController(WealthFeignClient feignClient, @Value("${wealth.bss.base-url}") String bssBase) {
		this.feignClient = feignClient;
		this.bssBase = bssBase;
	}

	@Override
	public ResponseEntity<ApiResponse<MovieListDto, Void>> list(String authorization) throws KarthiException {
		LOGGER.info("Entering movie list BFF");
		return handleResponse(feignClient.movieList(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<MovieListDto, Void>> act(String authorization, MovieActionRequestDto request) throws KarthiException {
		LOGGER.info("Entering movie action BFF");
		return handleResponse(feignClient.movieAction(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<MovieDto, Void>> uploadStart(String authorization, MovieUploadStartRequestDto request) throws KarthiException {
		LOGGER.info("Entering movie upload start BFF");
		return handleResponse(feignClient.movieUploadStart(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<MovieDto, Void>> uploadComplete(String authorization, String id) throws KarthiException {
		LOGGER.info("Entering movie upload complete BFF");
		return handleResponse(feignClient.movieUploadComplete(authorization, RequestHeaderUtil.getIp(), id));
	}

	@Override
	public ResponseEntity<ApiResponse<MovieTicketDto, Void>> ticket(String authorization, MovieTicketRequestDto request) throws KarthiException {
		return handleResponse(feignClient.movieTicket(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<MovieDto, Void>> link(String authorization, MovieLinkRequestDto request) throws KarthiException {
		return handleResponse(feignClient.movieLink(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<MoviePartyListDto, Void>> partyList(String authorization) throws KarthiException {
		return handleResponse(feignClient.moviePartyList(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<MoviePartyListDto, Void>> partyCreate(String authorization, MoviePartyCreateRequestDto request) throws KarthiException {
		return handleResponse(feignClient.moviePartyCreate(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<MoviePartyStateDto, Void>> partyJoin(String authorization, MoviePartyIdRequestDto request) throws KarthiException {
		return handleResponse(feignClient.moviePartyJoin(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<MoviePartyStateDto, Void>> partyState(String authorization, MoviePartyIdRequestDto request) throws KarthiException {
		return handleResponse(feignClient.moviePartyState(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<MoviePartyStateDto, Void>> partyControl(String authorization, MoviePartyControlRequestDto request) throws KarthiException {
		return handleResponse(feignClient.moviePartyControl(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<Boolean, Void>> partySignal(String authorization, MoviePartySignalRequestDto request) throws KarthiException {
		return handleResponse(feignClient.moviePartySignal(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<MoviePartyListDto, Void>> partyClose(String authorization, MoviePartyIdRequestDto request) throws KarthiException {
		return handleResponse(feignClient.moviePartyClose(authorization, RequestHeaderUtil.getIp(), request));
	}

	// Passes one slice of the movie from the BSS to the browser, so the site can play it without the movie address. The BSS caps each slice.
	@Override
	public ResponseEntity<StreamingResponseBody> stream(String authorization, String id, String range) throws KarthiException, IOException {
		if (id == null || !id.matches(WealthConstants.MOVIE_ID_PATTERN)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
		MovieTicketRequestDto ask = new MovieTicketRequestDto();
		ask.setId(id);
		ask.setScope(WealthConstants.MOVIE_SCOPE_WATCH);
		ApiResponse<MovieTicketDto, Void> ticket = feignClient.movieTicket(authorization, RequestHeaderUtil.getIp(), ask).getBody();
		if (ticket == null || ticket.getStatus() != 1 || ticket.getData() == null || ticket.getData().getTicket() == null) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}
		String url = bssBase + String.format(WealthConstants.BSS_MOVIE_FILE_STREAM, id, URLEncoder.encode(ticket.getData().getTicket(), StandardCharsets.UTF_8));
		HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
		connection.setConnectTimeout(WealthConstants.MOVIE_CONNECT_TIMEOUT_MS);
		connection.setReadTimeout(WealthConstants.MOVIE_READ_TIMEOUT_MS);
		connection.setRequestProperty(HttpHeaders.RANGE, range == null || range.isBlank() ? WealthConstants.MOVIE_DEFAULT_RANGE : range);
		int status = connection.getResponseCode();
		if (status != HttpStatus.OK.value() && status != HttpStatus.PARTIAL_CONTENT.value()) {
			connection.disconnect();
			return ResponseEntity.status(status == HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE.value() ? status : HttpStatus.BAD_GATEWAY.value()).build();
		}
		ResponseEntity.BodyBuilder out = ResponseEntity.status(status);
		for (String name : new String[] { HttpHeaders.CONTENT_TYPE, HttpHeaders.CONTENT_RANGE, HttpHeaders.CONTENT_LENGTH, HttpHeaders.ACCEPT_RANGES }) {
			String value = connection.getHeaderField(name);
			if (value != null) {
				out.header(name, value);
			}
		}
		out.header(HttpHeaders.CACHE_CONTROL, "private, no-store");
		return out.body(sink -> {
			try (InputStream in = connection.getInputStream()) {
				in.transferTo(sink);
			} finally {
				connection.disconnect();
			}
		});
	}
}
