package com.bookStore.bookstore.models.mappers;

import com.bookStore.bookstore.models.dto.request.BookRequest;
import com.bookStore.bookstore.models.dto.response.BookResponse;
import com.bookStore.bookstore.models.entity.BookEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, builder = @Builder(disableBuilder = true))
public interface BookMapper {

	@Mapping(target = "id", ignore = true)
	BookEntity toEntity(BookRequest request);

	BookResponse toResponse(BookEntity book);

	@BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
	@Mapping(target = "id", ignore = true)
	void updateFromRequest(BookRequest request, @MappingTarget BookEntity book);
}