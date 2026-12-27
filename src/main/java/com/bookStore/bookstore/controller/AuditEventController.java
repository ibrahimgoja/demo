package com.bookStore.bookstore.controller;

import com.bookStore.bookstore.service.AuditEventService;
import com.bookStore.bookstore.web.dto.AuditEventResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/audit-events")
@RequiredArgsConstructor
public class AuditEventController {

	private final AuditEventService auditEventService;

	@GetMapping
	@PreAuthorize("hasRole('SUPER-ADMIN')")
	public ResponseEntity<Page<AuditEventResponse>> list(
			@RequestParam(required = false, defaultValue = "0") int page,
			@RequestParam(required = false, defaultValue = "20") int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "occurredAt"));
		return ResponseEntity.ok(auditEventService.findAll(pageable));
	}
}
