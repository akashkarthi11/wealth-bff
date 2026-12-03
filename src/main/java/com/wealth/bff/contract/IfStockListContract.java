package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.invest.StockListDto;
import com.wealth.common.model.dto.invest.StockSearchRequestDto;

// The list of every listed share (NSE and BSE). Signed-in users; the list is the same for everyone.
@RequestMapping(WealthConstants.STOCKS_BASE)
public interface IfStockListContract {

	@PostMapping(WealthConstants.STOCKS_SEARCH)
	ResponseEntity<ApiResponse<StockListDto, Void>> search(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody StockSearchRequestDto request) throws KarthiException;
}
