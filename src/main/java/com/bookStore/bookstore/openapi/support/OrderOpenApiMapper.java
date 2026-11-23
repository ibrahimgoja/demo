package com.bookStore.bookstore.openapi.support;

import com.bookStore.bookstore.models.dto.response.OrderResponse;
import com.bookStore.bookstore.openapi.model.PageOrderResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderOpenApiMapper {

	@Mapping(target = "orderedAt", source = "orderedAt", qualifiedByName = "localDateTimeToOffset")
	com.bookStore.bookstore.openapi.model.OrderResponse toOpenApiResponse(OrderResponse response);

	List<com.bookStore.bookstore.openapi.model.OrderResponse> toOpenApiResponseList(List<OrderResponse> responses);

	default PageOrderResponse toPageOrderResponse(Page<OrderResponse> page) {
		PageOrderResponse result = new PageOrderResponse();
		result.setContent(toOpenApiResponseList(page.getContent()));
		OpenApiPageSupport.copyMetadata(page, result);
		return result;
	}

	@Named("localDateTimeToOffset")
	default OffsetDateTime localDateTimeToOffset(LocalDateTime value) {
		return value == null ? null : value.atOffset(ZoneOffset.UTC);
	}
}