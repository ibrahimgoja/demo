package com.bookStore.bookstore.openapi.support;

import com.bookStore.bookstore.models.dto.request.OrderItemRequest;
import com.bookStore.bookstore.models.dto.response.OrderItemResponse;
import com.bookStore.bookstore.openapi.model.PageOrderItemResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderItemOpenApiMapper {

	OrderItemRequest toInternalRequest(com.bookStore.bookstore.openapi.model.OrderItemRequest request);

	com.bookStore.bookstore.openapi.model.OrderItemResponse toOpenApiResponse(OrderItemResponse response);

	List<com.bookStore.bookstore.openapi.model.OrderItemResponse> toOpenApiResponseList(List<OrderItemResponse> responses);

	default PageOrderItemResponse toPageOrderItemResponse(Page<OrderItemResponse> page) {
		PageOrderItemResponse result = new PageOrderItemResponse();
		result.setContent(toOpenApiResponseList(page.getContent()));
		OpenApiPageSupport.copyMetadata(page, result);
		return result;
	}
}