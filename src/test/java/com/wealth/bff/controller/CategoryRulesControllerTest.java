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

	private static com.wealth.common.model.dto.transaction.CategoryRenameRequestDto renameOf(String kind, String from, String to) {
		com.wealth.common.model.dto.transaction.CategoryRenameRequestDto request = new com.wealth.common.model.dto.transaction.CategoryRenameRequestDto();
		request.setKind(kind);
		request.setFrom(from);
		request.setTo(to);
		return request;
	}

	@Test
	void aRenameIsForwardedAndABadOneNeverReachesTheBss() {
		var request = renameOf("expense", "FOOD", "food");
		ApiResponse<CategorySetResultDto, Void> done = new ApiResponse<>();
		when(feign.transactionsCategoryRename("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(done));
		assertEquals(done, controller.categoryRename("Bearer t", request).getBody());

		WealthFeignClient untouched = mock(WealthFeignClient.class);
		CategoryRulesController strict = new CategoryRulesController(untouched);
		for (var bad : java.util.Arrays.asList(null, renameOf(null, "a", "b"), renameOf("expense", " ", "b"), renameOf("expense", "a", null), renameOf("expense", "a", " "), renameOf("expense", "a", "x".repeat(61)))) {
			assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> strict.categoryRename("Bearer t", bad)).getMessage());
		}
		verifyNoInteractions(untouched);
	}

	@Test
	void aGroupIsForwardedWhenItIsOneShortWordAndRefusedOtherwise() {
		CategorySetRequestDto set = ask("11111111-1111-1111-1111-111111111111", "Gold");
		set.setKind("investment");
		ApiResponse<CategorySetResultDto, Void> saved = new ApiResponse<>();
		when(feign.transactionsCategorySet("Bearer t", "203.0.113.5", set)).thenReturn(ResponseEntity.ok(saved));
		var move = renameOf("expense", "investment", "investment");
		move.setToKind("investment");
		ApiResponse<CategorySetResultDto, Void> moved = new ApiResponse<>();
		when(feign.transactionsCategoryRename("Bearer t", "203.0.113.5", move)).thenReturn(ResponseEntity.ok(moved));

		assertEquals(saved, controller.categorySet("Bearer t", set).getBody());
		assertEquals(moved, controller.categoryRename("Bearer t", move).getBody());

		WealthFeignClient untouched = mock(WealthFeignClient.class);
		CategoryRulesController strict = new CategoryRulesController(untouched);
		for (String bad : new String[] { "Investments!", "two words", "x".repeat(21) }) {
			CategorySetRequestDto badSet = ask("11111111-1111-1111-1111-111111111111", "Gold");
			badSet.setKind(bad);
			var badMove = renameOf("expense", "a", "a");
			badMove.setToKind(bad);
			assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> strict.categorySet("Bearer t", badSet)).getMessage());
			assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> strict.categorySimilar("Bearer t", badSet)).getMessage());
			assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> strict.categoryRename("Bearer t", badMove)).getMessage());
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
