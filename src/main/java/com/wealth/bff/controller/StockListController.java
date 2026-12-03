package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.constants.WealthConstants;
import com.wealth.bff.contract.IfStockListContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.invest.StockListDto;
import com.wealth.common.model.dto.invest.StockSearchRequestDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class StockListController extends WealthBaseController implements IfStockListContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(StockListController.class);

	private final WealthFeignClient feignClient;

	public StockListController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<StockListDto, Void>> search(String authorization, StockSearchRequestDto request) throws KarthiException {
		LOGGER.info("Entering stocks search BFF");
		if (request == null || (request.getQuery() != null && request.getQuery().length() > WealthConstants.STOCK_QUERY_EDGE_MAX)
				|| (request.getExchange() != null && request.getExchange().length() > WealthConstants.STOCK_QUERY_EDGE_MAX)) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
		return handleResponse(feignClient.stocksSearch(authorization, RequestHeaderUtil.getIp(), request));
	}
}
