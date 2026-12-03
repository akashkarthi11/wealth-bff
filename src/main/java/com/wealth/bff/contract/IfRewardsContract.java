package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.reward.OfferDto;
import com.wealth.common.model.dto.reward.OffersDto;
import com.wealth.common.model.dto.reward.RewardsViewDto;

// The signed-in user's rewards: credited and expected cashback. Every call is for the caller's own data.
@RequestMapping(WealthConstants.REWARDS_BASE)
public interface IfRewardsContract {

	@PostMapping(WealthConstants.REWARDS_VIEW)
	ResponseEntity<ApiResponse<RewardsViewDto, Void>> view(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.REWARDS_OFFERS)
	ResponseEntity<ApiResponse<OffersDto, Void>> offers(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.REWARDS_OFFER_SAVE)
	ResponseEntity<ApiResponse<OffersDto, Void>> saveOffer(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody OfferDto request) throws KarthiException;

	@PostMapping(WealthConstants.REWARDS_OFFER_DELETE)
	ResponseEntity<ApiResponse<OffersDto, Void>> deleteOffer(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody IdRequestDto request) throws KarthiException;
}
