package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.transaction.CategoryRenameRequestDto;
import com.wealth.common.model.dto.transaction.CategoryRuleListDto;
import com.wealth.common.model.dto.transaction.CategorySetRequestDto;
import com.wealth.common.model.dto.transaction.CategorySetResultDto;
import com.wealth.common.model.dto.transaction.CategorySimilarDto;

// Signed-in users; the call needs the token. The BSS works only on the caller's own transactions and rules.
@RequestMapping(WealthConstants.TRANSACTIONS_BASE)
public interface IfCategoryRulesContract {

	@PostMapping(WealthConstants.TRANSACTIONS_CATEGORY_SIMILAR)
	ResponseEntity<ApiResponse<CategorySimilarDto, Void>> categorySimilar(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody CategorySetRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.TRANSACTIONS_CATEGORY_SET)
	ResponseEntity<ApiResponse<CategorySetResultDto, Void>> categorySet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody CategorySetRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.TRANSACTIONS_CATEGORY_RENAME)
	ResponseEntity<ApiResponse<CategorySetResultDto, Void>> categoryRename(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody CategoryRenameRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.TRANSACTIONS_CATEGORY_RULES)
	ResponseEntity<ApiResponse<CategoryRuleListDto, Void>> categoryRules(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.TRANSACTIONS_CATEGORY_RULE_DELETE)
	ResponseEntity<ApiResponse<Boolean, Void>> categoryRuleDelete(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization, @RequestBody IdRequestDto request)
			throws KarthiException;
}
