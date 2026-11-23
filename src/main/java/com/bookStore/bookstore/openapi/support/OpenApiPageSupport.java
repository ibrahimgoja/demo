package com.bookStore.bookstore.openapi.support;

import com.bookStore.bookstore.openapi.model.PageBookResponse;
import com.bookStore.bookstore.openapi.model.PageCartItemResponse;
import com.bookStore.bookstore.openapi.model.PageOrderItemResponse;
import com.bookStore.bookstore.openapi.model.PageOrderResponse;
import com.bookStore.bookstore.openapi.model.PageUserResponse;
import org.springframework.data.domain.Page;

public final class OpenApiPageSupport {

	private OpenApiPageSupport() {
	}

	public static void copyMetadata(Page<?> page, PageBookResponse target) {
		copy(page, target);
	}

	public static void copyMetadata(Page<?> page, PageUserResponse target) {
		copy(page, target);
	}

	public static void copyMetadata(Page<?> page, PageCartItemResponse target) {
		copy(page, target);
	}

	public static void copyMetadata(Page<?> page, PageOrderResponse target) {
		copy(page, target);
	}

	public static void copyMetadata(Page<?> page, PageOrderItemResponse target) {
		copy(page, target);
	}

	private static void copy(Page<?> page, PageBookResponse target) {
		target.setTotalElements(page.getTotalElements());
		target.setTotalPages(page.getTotalPages());
		target.setSize(page.getSize());
		target.setNumber(page.getNumber());
		target.setFirst(page.isFirst());
		target.setLast(page.isLast());
		target.setEmpty(page.isEmpty());
		target.setNumberOfElements(page.getNumberOfElements());
	}

	private static void copy(Page<?> page, PageUserResponse target) {
		target.setTotalElements(page.getTotalElements());
		target.setTotalPages(page.getTotalPages());
		target.setSize(page.getSize());
		target.setNumber(page.getNumber());
		target.setFirst(page.isFirst());
		target.setLast(page.isLast());
		target.setEmpty(page.isEmpty());
		target.setNumberOfElements(page.getNumberOfElements());
	}

	private static void copy(Page<?> page, PageCartItemResponse target) {
		target.setTotalElements(page.getTotalElements());
		target.setTotalPages(page.getTotalPages());
		target.setSize(page.getSize());
		target.setNumber(page.getNumber());
		target.setFirst(page.isFirst());
		target.setLast(page.isLast());
		target.setEmpty(page.isEmpty());
		target.setNumberOfElements(page.getNumberOfElements());
	}

	private static void copy(Page<?> page, PageOrderResponse target) {
		target.setTotalElements(page.getTotalElements());
		target.setTotalPages(page.getTotalPages());
		target.setSize(page.getSize());
		target.setNumber(page.getNumber());
		target.setFirst(page.isFirst());
		target.setLast(page.isLast());
		target.setEmpty(page.isEmpty());
		target.setNumberOfElements(page.getNumberOfElements());
	}

	private static void copy(Page<?> page, PageOrderItemResponse target) {
		target.setTotalElements(page.getTotalElements());
		target.setTotalPages(page.getTotalPages());
		target.setSize(page.getSize());
		target.setNumber(page.getNumber());
		target.setFirst(page.isFirst());
		target.setLast(page.isLast());
		target.setEmpty(page.isEmpty());
		target.setNumberOfElements(page.getNumberOfElements());
	}
}