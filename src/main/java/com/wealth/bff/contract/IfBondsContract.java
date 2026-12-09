package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.invest.BondDto;
import com.wealth.common.model.dto.invest.BondListDto;
import com.wealth.common.model.dto.invest.BondLookupDto;
import com.wealth.common.model.dto.invest.BondLookupRequestDto;
import com.wealth.common.model.dto.invest.BondSaveRequestDto;

// Signed-in users; the call needs the token. The BSS returns only that user's bonds and keeps the lookup and the save for an admin.
@RequestMapping(WealthConstants.INVESTMENTS_BASE)
public interface IfBondsContract {

	@PostMapping(WealthConstants.INVESTMENTS_BOND_LIST)
	ResponseEntity<ApiResponse<BondListDto, Void>> bondList(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.INVESTMENTS_BOND_LOOKUP)
	ResponseEntity<ApiResponse<BondLookupDto, Void>> bondLookup(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody BondLookupRequestDto request)
			throws KarthiException;

	@PostMapping(WealthConstants.INVESTMENTS_BOND_SAVE)
	ResponseEntity<ApiResponse<BondDto, Void>> bondSave(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody BondSaveRequestDto request)
			throws KarthiException;
}
