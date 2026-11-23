package com.bookStore.bookstore.openapi.support;

import com.bookStore.bookstore.models.dto.request.BookRequest;
import com.bookStore.bookstore.models.dto.response.BookResponse;
import com.bookStore.bookstore.openapi.model.PageBookResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BookOpenApiMapper {

	BookRequest toInternalRequest(com.bookStore.bookstore.openapi.model.BookRequest request);

	com.bookStore.bookstore.openapi.model.BookResponse toOpenApiResponse(BookResponse response);

	List<com.bookStore.bookstore.openapi.model.BookResponse> toOpenApiResponseList(List<BookResponse> responses);

	default PageBookResponse toPageBookResponse(Page<BookResponse> page) {
		PageBookResponse result = new PageBookResponse();
		result.setContent(toOpenApiResponseList(page.getContent()));
		OpenApiPageSupport.copyMetadata(page, result);
		return result;
	}
}