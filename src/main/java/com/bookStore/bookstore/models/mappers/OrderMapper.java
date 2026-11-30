package com.bookStore.bookstore.models.mappers;

import com.bookStore.bookstore.models.entity.OrderEntity;
import com.bookStore.bookstore.openapi.model.OrderResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderMapper {

	@Mapping(source = "user.id", target = "userId")
	@Mapping(source = "orderedAt", target = "orderedAt")
	OrderResponse toResponse(OrderEntity order);

	default OffsetDateTime map(LocalDateTime value) {
		return value == null ? null : value.atOffset(ZoneOffset.UTC);
	}
}