package com.bookStore.bookstore.openapi.support;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class OpenApiPageableSupport {

	private OpenApiPageableSupport() {
	}

	public static Pageable toPageable(Integer page, Integer size, String sort, String defaultSortExpression) {
		int pageIndex = page != null ? page : 0;
		int pageSize = size != null ? size : 10;
		String effectiveSort = (sort == null || sort.isBlank()) ? defaultSortExpression : sort;
		return PageRequest.of(pageIndex, pageSize, parseSort(effectiveSort));
	}

	private static Sort parseSort(String sort) {
		String[] parts = sort.split(",", 2);
		String property = parts[0].trim();
		if (parts.length == 1 || parts[1].isBlank()) {
			return Sort.by(property);
		}
		Sort.Direction direction = "desc".equalsIgnoreCase(parts[1].trim())
				? Sort.Direction.DESC
				: Sort.Direction.ASC;
		return Sort.by(direction, property);
	}
}