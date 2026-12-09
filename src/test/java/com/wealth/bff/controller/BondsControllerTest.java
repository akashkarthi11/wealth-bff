package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.invest.BondDto;
import com.wealth.common.model.dto.invest.BondListDto;
import com.wealth.common.model.dto.invest.BondLookupDto;
import com.wealth.common.model.dto.invest.BondLookupRequestDto;
import com.wealth.common.model.dto.invest.BondSaveRequestDto;
import com.wealth.common.model.dto.invest.BondTermsDto;
import com.wealth.common.model.dto.invest.HoldingSaveRequestDto;
import com.wealth.common.utils.generic.RequestHeaderUtil;

class BondsControllerTest {

	private WealthFeignClient feign;
	private BondsController controller;

	@BeforeEach
	void setUp() {
		feign = mock(WealthFeignClient.class);
		controller = new BondsController(feign);
		RequestHeaderUtil.setIp("203.0.113.5");
	}

	@AfterEach
	void tearDown() {
		RequestHeaderUtil.clear();
	}

	private static BondSaveRequestDto bond() {
		HoldingSaveRequestDto holding = new HoldingSaveRequestDto();
		holding.setAccountId("11111111-2222-3333-4444-555555555555");
		holding.setAssetClass("bond");
		holding.setName("B.N. Agritech Limited");
		holding.setUnit("unit");
		holding.setQuantity(BigDecimal.ONE);
		BondSaveRequestDto request = new BondSaveRequestDto();
		request.setHolding(holding);
		request.setTerms(new BondTermsDto());
		return request;
	}

	@Test
	void theBondListIsForwardedWithTheTokenAndTheCallerIp() {
		ApiResponse<BondListDto, Void> body = new ApiResponse<>();
		when(feign.investmentsBondList("Bearer t", "203.0.113.5")).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, controller.bondList("Bearer t").getBody());
	}

	@Test
	void aLookupIsForwardedAndAnEmptyOrOverlongQueryNeverReachesTheBss() {
		BondLookupRequestDto request = new BondLookupRequestDto();
		request.setQuery("INE00XL07015");
		ApiResponse<BondLookupDto, Void> body = new ApiResponse<>();
		when(feign.investmentsBondLookup("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, controller.bondLookup("Bearer t", request).getBody());

		WealthFeignClient untouched = mock(WealthFeignClient.class);
		BondsController strict = new BondsController(untouched);
		request.setQuery(" ");
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> strict.bondLookup("Bearer t", request)).getMessage());
		request.setQuery("x".repeat(81));
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> strict.bondLookup("Bearer t", request)).getMessage());
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> strict.bondLookup("Bearer t", null)).getMessage());
		verifyNoInteractions(untouched);
	}

	@Test
	void aBondSaveIsForwardedAndOneWithoutTermsOrWithABadHoldingNeverReachesTheBss() {
		BondSaveRequestDto request = bond();
		ApiResponse<BondDto, Void> body = new ApiResponse<>();
		when(feign.investmentsBondSave("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, controller.bondSave("Bearer t", request).getBody());

		WealthFeignClient untouched = mock(WealthFeignClient.class);
		BondsController strict = new BondsController(untouched);
		BondSaveRequestDto noTerms = bond();
		noTerms.setTerms(null);
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> strict.bondSave("Bearer t", noTerms)).getMessage());
		BondSaveRequestDto noName = bond();
		noName.getHolding().setName(" ");
		assertEquals(BaseError.INVALID_REQUEST, assertThrows(KarthiException.class, () -> strict.bondSave("Bearer t", noName)).getMessage());
		verifyNoInteractions(untouched);
	}

	// The calendar is shown while the form is still being filled in, so a preview does not need the holding's name yet.
	@Test
	void aPreviewIsForwardedBeforeTheNameIsTyped() {
		BondSaveRequestDto request = bond();
		request.getHolding().setName("");
		request.setPreviewOnly(true);
		ApiResponse<BondDto, Void> body = new ApiResponse<>();
		when(feign.investmentsBondSave("Bearer t", "203.0.113.5", request)).thenReturn(ResponseEntity.ok(body));

		assertEquals(body, controller.bondSave("Bearer t", request).getBody());
	}
}
