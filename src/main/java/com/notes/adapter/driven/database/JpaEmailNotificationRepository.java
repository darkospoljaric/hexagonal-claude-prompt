package com.notes.adapter.driven.database;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaEmailNotificationRepository extends JpaRepository<EmailNotificationEntity, String> {
}
