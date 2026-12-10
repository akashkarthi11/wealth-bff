package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.invest.OrderBlockBoardDto;
import com.wealth.common.model.dto.invest.OrderBlockRequestDto;
import com.wealth.common.model.dto.invest.OrderBlockResultDto;

// Order blocks of one share from Angel One candles, worked out by the BSS. The menu is checked in the BSS.
@RequestMapping(WealthConstants.ORDER_BLOCK_BASE)
public interface IfOrderBlockContract {

	@PostMapping(WealthConstants.ORDER_BLOCK_SCAN)
	ResponseEntity<ApiResponse<OrderBlockResultDto, Void>> scan(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody OrderBlockRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.ORDER_BLOCK_BOARD)
	ResponseEntity<ApiResponse<OrderBlockBoardDto, Void>> board(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;
}
