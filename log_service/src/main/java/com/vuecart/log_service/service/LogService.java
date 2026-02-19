package com.vuecart.log_service.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vuecart.log_service.dto.LogRequest;
import com.vuecart.log_service.entity.ServiceLog;
import com.vuecart.log_service.repository.LogRepository;

@Service
public class LogService {

	private final LogRepository repository;

	public LogService(LogRepository repository) {
		this.repository = repository;
	}

	@Async("logExecutor")
	@Transactional
	public void save(LogRequest req) {

		try {

			if (req == null || req.serviceName() == null || req.eventType() == null) {
				return;
			}

			ServiceLog log = mapToEntity(req);

			repository.save(log);

		} catch (Exception ex) {
			System.err.println("Log persistence failed: " + ex.getMessage());
		}
	}

	private ServiceLog mapToEntity(LogRequest req) {

		ServiceLog log = new ServiceLog();

		log.setServiceName(req.serviceName());
		log.setEventType(req.eventType());
		log.setLevel(req.level());
		log.setUserId(req.userId());
		log.setRequestId(req.requestId());
		log.setCorrelationId(req.correlationId());
		log.setMessage(req.message());
		log.setPayload(req.payload());

		return log;
	}
}
