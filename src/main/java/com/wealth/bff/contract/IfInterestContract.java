package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.interest.InterestAccountRequestDto;
import com.wealth.common.model.dto.interest.InterestAccountResultDto;
import com.wealth.common.model.dto.interest.InterestViewDto;

// The Interest screen: each signed-in user sees and sets up their own accounts; the BSS checks the account is theirs.
@RequestMapping(WealthConstants.INTEREST_BASE)
public interface IfInterestContract {

	@PostMapping(WealthConstants.INTEREST_VIEW)
	ResponseEntity<ApiResponse<InterestViewDto, Void>> view(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.INTEREST_ACCOUNT_UPDATE)
	ResponseEntity<ApiResponse<InterestAccountResultDto, Void>> updateAccount(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody InterestAccountRequestDto request) throws KarthiException;
}
