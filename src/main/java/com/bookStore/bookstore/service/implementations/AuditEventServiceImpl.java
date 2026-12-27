package com.bookStore.bookstore.service.implementations;

import com.bookStore.bookstore.repository.AuditEventRepository;
import com.bookStore.bookstore.service.AuditEventService;
import com.bookStore.bookstore.web.dto.AuditEventResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditEventServiceImpl implements AuditEventService {

	private final AuditEventRepository auditEventRepository;

	@Override
	public Page<AuditEventResponse> findAll(Pageable pageable) {
		return auditEventRepository.findAll(pageable).map(AuditEventResponse::from);
	}

}