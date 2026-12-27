package com.wealth.bff.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfOpenContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.open.OpenBankRateDto;
import com.wealth.common.model.dto.open.OpenMenuDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class OpenController extends WealthBaseController implements IfOpenContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(OpenController.class);

	private final WealthFeignClient feignClient;

	public OpenController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<List<OpenMenuDto>, Void>> menu() throws KarthiException {
		LOGGER.info("Entering open menu BFF");
		return handleResponse(feignClient.openMenu(RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<List<OpenBankRateDto>, Void>> bankRates() throws KarthiException {
		LOGGER.info("Entering open bank rates BFF");
		return handleResponse(feignClient.openBankRates(RequestHeaderUtil.getIp()));
	}
}
