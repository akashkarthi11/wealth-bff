package com.wealth.bff.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.discover2.Discover2ListDto;
import com.wealth.common.model.dto.discover2.Discover2SettingsDto;
import com.wealth.common.model.dto.discover2.Discover2SettingsRequestDto;

// AI Discover 2: the market-wide scan and its Top list, worked out by the BSS. The menu is checked in the BSS.
@RequestMapping(WealthConstants.DISCOVER2_BASE)
public interface IfDiscover2Contract {

	@PostMapping(WealthConstants.DISCOVER2_LIST)
	ResponseEntity<ApiResponse<Discover2ListDto, Void>> list(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	// Admin: the scan's shortlist size (Settings > Environment). Decided and kept in the BSS.
	@PostMapping(WealthConstants.DISCOVER2_SETTINGS_GET)
	ResponseEntity<ApiResponse<Discover2SettingsDto, Void>> settingsGet(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;

	@PostMapping(WealthConstants.DISCOVER2_SETTINGS_UPDATE)
	ResponseEntity<ApiResponse<Discover2SettingsDto, Void>> settingsUpdate(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization,
			@RequestBody Discover2SettingsRequestDto request) throws KarthiException;

	@PostMapping(WealthConstants.DISCOVER2_SETTINGS_RESET)
	ResponseEntity<ApiResponse<Discover2SettingsDto, Void>> settingsReset(@RequestHeader(WealthConstants.HEADER_AUTHORIZATION) String authorization) throws KarthiException;
}
