package com.vuecart.log_service.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.Type;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "service_logs", schema = "log")
@Getter
@Setter
public class ServiceLog {

	@Id
	@GeneratedValue
	private UUID id;

	@Column(name = "service_name", nullable = false)
	private String serviceName;

	@Column(name = "event_type", nullable = false)
	private String eventType;

	@Column(nullable = false)
	private String level;

	private String userId;
	private String requestId;
	private String correlationId;

	@Column(columnDefinition = "TEXT")
	private String message;

	@Type(JsonBinaryType.class)
	@Column(columnDefinition = "jsonb")
	private Object payload;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();
}
