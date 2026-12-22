package com.wealth.bff.contract;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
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

// Movies kept on the BSS movie disk. Admin only; the BSS checks it. The file bytes never pass through here.
@RequestMapping(WealthConstants.MOVIE_BASE)
public interface IfMovieContract {

	@PostMapping(WealthConstants.MOVIE_LIST)
	ResponseEntity<ApiResponse<MovieListDto, Void>> list(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.MOVIE_ACTION)
	ResponseEntity<ApiResponse<MovieListDto, Void>> act(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody MovieActionRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.MOVIE_UPLOAD_START)
	ResponseEntity<ApiResponse<MovieDto, Void>> uploadStart(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody MovieUploadStartRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.MOVIE_UPLOAD_COMPLETE)
	ResponseEntity<ApiResponse<MovieDto, Void>> uploadComplete(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@PathVariable("id") String id) throws KarthiException;

	@PostMapping(WealthConstants.MOVIE_TICKET)
	ResponseEntity<ApiResponse<MovieTicketDto, Void>> ticket(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody MovieTicketRequestDto request) throws KarthiException;

	@GetMapping(WealthConstants.MOVIE_STREAM)
	ResponseEntity<StreamingResponseBody> stream(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @PathVariable("id") String id,
			@RequestHeader(value = "Range", required = false) String range) throws KarthiException, IOException;

	@PostMapping(WealthConstants.MOVIE_UPLOAD_LINK)
	ResponseEntity<ApiResponse<MovieDto, Void>> link(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody MovieLinkRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.MOVIE_PARTY_LIST)
	ResponseEntity<ApiResponse<MoviePartyListDto, Void>> partyList(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.MOVIE_PARTY_CREATE)
	ResponseEntity<ApiResponse<MoviePartyListDto, Void>> partyCreate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody MoviePartyCreateRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.MOVIE_PARTY_JOIN)
	ResponseEntity<ApiResponse<MoviePartyStateDto, Void>> partyJoin(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody MoviePartyIdRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.MOVIE_PARTY_STATE)
	ResponseEntity<ApiResponse<MoviePartyStateDto, Void>> partyState(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody MoviePartyIdRequestDto request) throws KarthiException;

	// Host or guest control; action source (host only) sets where everyone watches from.
	@PostMapping(WealthConstants.MOVIE_PARTY_CONTROL)
	ResponseEntity<ApiResponse<MoviePartyStateDto, Void>> partyControl(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody MoviePartyControlRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.MOVIE_PARTY_SIGNAL)
	ResponseEntity<ApiResponse<Boolean, Void>> partySignal(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody MoviePartySignalRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.MOVIE_PARTY_CLOSE)
	ResponseEntity<ApiResponse<MoviePartyListDto, Void>> partyClose(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody MoviePartyIdRequestDto request) throws KarthiException;
}
