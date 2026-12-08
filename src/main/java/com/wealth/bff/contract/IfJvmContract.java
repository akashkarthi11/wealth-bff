package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.admin.JvmCompactDto;
import com.wealth.common.model.dto.admin.JvmStatusDto;

// Memory of the BSS Java process, read by the BSS. Admin only, decided in the BSS.
@RequestMapping(WealthConstants.JVM_BASE)
public interface IfJvmContract {

	@PostMapping(WealthConstants.JVM_STATUS)
	ResponseEntity<ApiResponse<JvmStatusDto, Void>> status(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;

	@PostMapping(WealthConstants.JVM_COMPACT)
	ResponseEntity<ApiResponse<JvmCompactDto, Void>> compact(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization)
			throws KarthiException;
}
