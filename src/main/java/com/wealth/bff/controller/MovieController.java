package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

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

	public MovieController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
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
	public ResponseEntity<ApiResponse<MoviePartyListDto, Void>> partyClose(String authorization, MoviePartyIdRequestDto request) throws KarthiException {
		return handleResponse(feignClient.moviePartyClose(authorization, RequestHeaderUtil.getIp(), request));
	}
}
