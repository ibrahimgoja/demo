package com.bookStore.bookstore.openapi.support;

import com.bookStore.bookstore.models.dto.request.UserRequest;
import com.bookStore.bookstore.models.dto.response.UserResponse;
import com.bookStore.bookstore.openapi.model.PageUserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserOpenApiMapper {

	UserRequest toInternalRequest(com.bookStore.bookstore.openapi.model.UserRequest request);

	com.bookStore.bookstore.openapi.model.UserResponse toOpenApiResponse(UserResponse response);

	List<com.bookStore.bookstore.openapi.model.UserResponse> toOpenApiResponseList(List<UserResponse> responses);

	default PageUserResponse toPageUserResponse(Page<UserResponse> page) {
		PageUserResponse result = new PageUserResponse();
		result.setContent(toOpenApiResponseList(page.getContent()));
		OpenApiPageSupport.copyMetadata(page, result);
		return result;
	}
}