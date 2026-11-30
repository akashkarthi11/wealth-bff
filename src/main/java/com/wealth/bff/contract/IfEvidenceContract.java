package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.advisor.EvidenceDto;
import com.wealth.common.model.dto.advisor.EvidenceRunDto;

// The stock evidence is common to every user, so it is for an admin: the BSS checks the role of the token.
@RequestMapping(WealthConstants.EVIDENCE_BASE)
public interface IfEvidenceContract {

	@PostMapping(WealthConstants.EVIDENCE_COLLECT)
	ResponseEntity<ApiResponse<EvidenceRunDto, Void>> collect(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.EVIDENCE_STATUS)
	ResponseEntity<ApiResponse<EvidenceRunDto, Void>> status(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.EVIDENCE_LIST)
	ResponseEntity<ApiResponse<EvidenceDto, Void>> list(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;
}
