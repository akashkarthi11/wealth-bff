package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.IdRequestDto;
import com.wealth.common.model.dto.transaction.CategoryRuleListDto;
import com.wealth.common.model.dto.transaction.CategorySetRequestDto;
import com.wealth.common.model.dto.transaction.CategorySetResultDto;
import com.wealth.common.model.dto.transaction.CategorySimilarDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class CategoryRulesControllerTest {

	private WealthFeignClient feign;
	private CategoryRulesController controller;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		controller = new CategoryRulesController(feign);
		RequestHeaderUtil.setIp("203.0.113.5");
	}

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	private static CategorySetRequestDto ask(String id, String category) {
		CategorySetRequestDto request = new CategorySetRequestDto();
		request.setId(id);
		request.setCategory(category);
		return request;
	}

	@Test
	void similarAndSetAreForwardedWithTheTokenAndTheCallerIp() {
		CategorySetRequestDto request = ask("11111111-1111-1111-1111-111111111111", "Food");
		ApiResponse<CategorySimilarDto, Void> similar = new ApiResponse<>();
		ApiResponse<CategorySetResultDto, Void> set = new ApiResponse<>();
		when(feign.transactionsCategorySimilar("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(similar));
		when(feign.transactionsCategorySet("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(set));

		assertEquals(similar, controller.categorySimilar("Bearer t", request).getBody());
		assertEquals(set, controller.categorySet("Bearer t", request).getBody());
	}

	@Test
	void aSetWithoutAnIdOrACategoryOrWithALongOneNeverReachesTheBss() {
		WealthFeignClient untouched = mock(WealthFeignClient.class);
		CategoryRulesController strict = new CategoryRulesController(untouched);
		for (CategorySetRequestDto bad : new CategorySetRequestDto[] { null, ask(null, "Food"), ask(" ", "Food"), ask("a", null), ask("a", " "), ask("a", "x".repeat(61)) }) {
			assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> strict.categorySet("Bearer t", bad)).getMessage());
		}
		verifyNoInteractions(untouched);
	}

	@Test
	void similarMayComeWithoutACategoryButNotWithoutAnId() {
		CategorySetRequestDto request = ask("11111111-1111-1111-1111-111111111111", null);
		ApiResponse<CategorySimilarDto, Void> body = new ApiResponse<>();
		when(feign.transactionsCategorySimilar("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, controller.categorySimilar("Bearer t", request).getBody());
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> controller.categorySimilar("Bearer t", ask(null, "Food"))).getMessage());
	}

	@Test
	void theRuleListAndADeleteAreForwarded() {
		ApiResponse<CategoryRuleListDto, Void> list = new ApiResponse<>();
		when(feign.transactionsCategoryRules("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(list));
		IdRequestDto id = new IdRequestDto();
		id.setId("22222222-2222-2222-2222-222222222222");
		ApiResponse<Boolean, Void> removed = new ApiResponse<>();
		when(feign.transactionsCategoryRuleDelete("Bearer t", "203.0.113.5", id)).thenReturn(ResponseEntity.ok(removed));

		assertEquals(list, controller.categoryRules("Bearer t").getBody());
		assertEquals(removed, controller.categoryRuleDelete("Bearer t", id).getBody());
	}
}
