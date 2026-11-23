package com.bookStore.bookstore.openapi.support;

import com.bookStore.bookstore.models.dto.request.CartItemRequest;
import com.bookStore.bookstore.models.dto.response.CartItemResponse;
import com.bookStore.bookstore.openapi.model.PageCartItemResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CartItemOpenApiMapper {

	CartItemRequest toInternalRequest(com.bookStore.bookstore.openapi.model.CartItemRequest request);

	com.bookStore.bookstore.openapi.model.CartItemResponse toOpenApiResponse(CartItemResponse response);

	List<com.bookStore.bookstore.openapi.model.CartItemResponse> toOpenApiResponseList(List<CartItemResponse> responses);

	default PageCartItemResponse toPageCartItemResponse(Page<CartItemResponse> page) {
		PageCartItemResponse result = new PageCartItemResponse();
		result.setContent(toOpenApiResponseList(page.getContent()));
		OpenApiPageSupport.copyMetadata(page, result);
		return result;
	}
}