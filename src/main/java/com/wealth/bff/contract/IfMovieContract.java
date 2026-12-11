package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.movie.MovieActionRequestDto;
import com.wealth.common.model.dto.movie.MovieDto;
import com.wealth.common.model.dto.movie.MovieListDto;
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
}
