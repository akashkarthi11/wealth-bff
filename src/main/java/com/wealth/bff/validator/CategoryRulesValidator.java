package com.wealth.bff.validator;

import java.util.regex.Pattern;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.BaseError;
import com.wealth.common.generic.KarthiException;
import com.wealth.common.model.dto.transaction.CategoryRenameRequestDto;
import com.wealth.common.model.dto.transaction.CategorySetRequestDto;

// Edge checks only: a transaction id and a category of sane length. The BSS checks that the transaction is the caller's and the category may be used.
public final class CategoryRulesValidator {

	// A group, when one is given, is one short lowercase word; the BSS decides whether it may be used.
	private static final Pattern GROUP = Pattern.compile("[a-z_]{1,20}");

	private CategoryRulesValidator() {
	}

	private static boolean badGroup(String group) {
		return group != null && !group.isBlank() && !GROUP.matcher(group.trim()).matches();
	}

	public static void validateSimilar(CategorySetRequestDto request) {
		if (request == null || request.getId() == null || request.getId().isBlank() || (request.getCategory() != null && request.getCategory().length() > WealthConstants.CATEGORY_MAX_LENGTH)
				|| badGroup(request.getKind())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateRename(CategoryRenameRequestDto request) {
		if (request == null || request.getKind() == null || request.getKind().isBlank() || request.getFrom() == null || request.getFrom().isBlank() || request.getTo() == null
				|| request.getTo().isBlank() || request.getFrom().length() > WealthConstants.CATEGORY_MAX_LENGTH || request.getTo().length() > WealthConstants.CATEGORY_MAX_LENGTH || badGroup(request.getToKind())) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}

	public static void validateSet(CategorySetRequestDto request) {
		validateSimilar(request);
		if (request.getCategory() == null || request.getCategory().isBlank()) {
			throw new KarthiException(BaseError.INVALID_REQUEST);
		}
	}
}
