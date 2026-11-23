package com.bookStore.bookstore.models.mappers;

import com.bookStore.bookstore.models.dto.response.OrderResponse;
import com.bookStore.bookstore.models.entity.OrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderMapper {

	@Mapping(source = "user.id", target = "userId")
	OrderResponse toResponse(OrderEntity order);
}