package com.bookStore.bookstore.models.mappers;

import com.bookStore.bookstore.models.dto.request.UserRequest;
import com.bookStore.bookstore.models.dto.response.UserResponse;
import com.bookStore.bookstore.models.entity.UserEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, builder = @Builder(disableBuilder = true))
public interface UserMapper {

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "password", ignore = true)
	@Mapping(target = "cartItems", ignore = true)
	@Mapping(target = "orders", ignore = true)
	UserEntity toEntity(UserRequest request);

	UserResponse toResponse(UserEntity user);
}