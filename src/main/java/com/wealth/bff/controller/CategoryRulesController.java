package com.wealth.bff.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.bff.contract.IfCategoryRulesContract;
import com.wealth.bff.validator.AccountsValidator;
import com.wealth.bff.validator.CategoryRulesValidator;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.transaction.CategoryRenameRequestDto;
import com.wealth.common.model.dto.transaction.CategoryRuleListDto;
import com.wealth.common.model.dto.transaction.CategorySetRequestDto;
import com.wealth.common.model.dto.transaction.CategorySetResultDto;
import com.wealth.common.model.dto.transaction.CategorySimilarDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

@RestController
public class CategoryRulesController extends WealthBaseController implements IfCategoryRulesContract {

	private static final KarthiLogger LOGGER = new KarthiLogger(CategoryRulesController.class);

	private final WealthFeignClient feignClient;

	public CategoryRulesController(WealthFeignClient feignClient) {
		this.feignClient = feignClient;
	}

	@Override
	public ResponseEntity<ApiResponse<CategorySimilarDto, Void>> categorySimilar(String authorization, CategorySetRequestDto request) throws KarthiException {
		LOGGER.info("Entering categorySimilar BFF");
		CategoryRulesValidator.validateSimilar(request);
		return handleResponse(feignClient.transactionsCategorySimilar(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<CategorySetResultDto, Void>> categorySet(String authorization, CategorySetRequestDto request) throws KarthiException {
		LOGGER.info("Entering categorySet BFF");
		CategoryRulesValidator.validateSet(request);
		return handleResponse(feignClient.transactionsCategorySet(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<CategorySetResultDto, Void>> categoryRename(String authorization, CategoryRenameRequestDto request) throws KarthiException {
		LOGGER.info("Entering categoryRename BFF");
		CategoryRulesValidator.validateRename(request);
		return handleResponse(feignClient.transactionsCategoryRename(authorization, RequestHeaderUtil.getIp(), request));
	}

	@Override
	public ResponseEntity<ApiResponse<CategoryRuleListDto, Void>> categoryRules(String authorization) throws KarthiException {
		LOGGER.info("Entering categoryRules BFF");
		return handleResponse(feignClient.transactionsCategoryRules(authorization, RequestHeaderUtil.getIp()));
	}

	@Override
	public ResponseEntity<ApiResponse<Boolean, Void>> categoryRuleDelete(String authorization, IdRequestDto request) throws KarthiException {
		LOGGER.info("Entering categoryRuleDelete BFF");
		AccountsValidator.validateId(request);
		return handleResponse(feignClient.transactionsCategoryRuleDelete(authorization, RequestHeaderUtil.getIp(), request));
	}
}
