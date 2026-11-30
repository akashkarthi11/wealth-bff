package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfEvidenceContract;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.advisor.EvidenceDto;
import com.wealth.common.model.dto.advisor.EvidenceRunDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class EvidenceController extends WealthBaseController implements IfEvidenceContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(EvidenceController.class);

	private final WealthFeignClient feignClient;

	public EvidenceController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<EvidenceRunDto, Void>> collect(String authorization) throws KarthiException {
		LOGGER.info("Entering evidence collect BFF");
		return handleResponse(feignClient.evidenceCollect(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<EvidenceRunDto, Void>> status(String authorization) throws KarthiException {
		LOGGER.info("Entering evidence status BFF");
		return handleResponse(feignClient.evidenceStatus(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<EvidenceDto, Void>> list(String authorization) throws KarthiException {
		LOGGER.info("Entering evidence list BFF");
		return handleResponse(feignClient.evidenceList(authorization, RequestHeaderUtil.getIp()));
	}
}
