package com.wealth.bff.contract;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.open.OpenBankRateDto;
import com.wealth.common.model.dto.open.OpenMenuDto;

// Public: no sign-in, read only, nothing about any user (the interceptor lets the /open prefix through).
@RequestMapping(WealthConstants.OPEN_BASE)
public interface IfOpenContract {

	@PostMapping(WealthConstants.OPEN_MENU)
	ResponseEntity<ApiResponse<List<OpenMenuDto>, Void>> menu() throws KarthiException;

	@PostMapping(WealthConstants.OPEN_BANK_RATES)
	ResponseEntity<ApiResponse<List<OpenBankRateDto>, Void>> bankRates() throws KarthiException;
}
