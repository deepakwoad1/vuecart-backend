package com.vuecart.log_service.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vuecart.log_service.entity.ServiceLog;

public interface LogRepository extends JpaRepository<ServiceLog, UUID> {
}
