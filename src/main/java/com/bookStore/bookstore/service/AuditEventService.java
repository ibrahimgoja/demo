package com.bookStore.bookstore.service;

import com.bookStore.bookstore.web.dto.AuditEventResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuditEventService {

	Page<AuditEventResponse> findAll(Pageable pageable);
}