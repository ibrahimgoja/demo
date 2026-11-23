package com.bookStore.bookstore.models.mappers;

import com.bookStore.bookstore.models.dto.response.CartItemResponse;
import com.bookStore.bookstore.models.entity.CartItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CartItemMapper {

	@Mapping(source = "user.id", target = "userId")
	@Mapping(source = "book.id", target = "bookId")
	CartItemResponse toResponse(CartItemEntity item);
}