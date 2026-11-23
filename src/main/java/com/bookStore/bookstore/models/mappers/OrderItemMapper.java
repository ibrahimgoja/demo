package com.bookStore.bookstore.models.mappers;

import com.bookStore.bookstore.models.dto.response.OrderItemResponse;
import com.bookStore.bookstore.models.entity.OrderItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderItemMapper {

	@Mapping(source = "order.id", target = "orderId")
	@Mapping(source = "book.id", target = "bookId")
	OrderItemResponse toResponse(OrderItemEntity item);
}