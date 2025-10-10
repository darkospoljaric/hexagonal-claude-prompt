package com.notes.adapter.driven.database;

import com.notes.app.port.driven.EmailNotificationRepository;
import com.notes.domain.EmailNotification;

public class DatabaseEmailNotificationRepository implements EmailNotificationRepository {

    private final JpaEmailNotificationRepository jpaEmailNotificationRepository;

    public DatabaseEmailNotificationRepository(JpaEmailNotificationRepository jpaEmailNotificationRepository) {
        this.jpaEmailNotificationRepository = jpaEmailNotificationRepository;
    }

    @Override
    public EmailNotification save(EmailNotification emailNotification) {
        EmailNotificationEntity entity = toEntity(emailNotification);
        EmailNotificationEntity savedEntity = jpaEmailNotificationRepository.save(entity);
        return toDomain(savedEntity);
    }

    private EmailNotificationEntity toEntity(EmailNotification emailNotification) {
        return new EmailNotificationEntity(
                emailNotification.getId(),
                emailNotification.getRecipient(),
                emailNotification.getSubject(),
                emailNotification.getBody(),
                emailNotification.getSentAt(),
                emailNotification.getNoteId()
        );
    }

    private EmailNotification toDomain(EmailNotificationEntity entity) {
        return new EmailNotification(
                entity.getId(),
                entity.getRecipient(),
                entity.getSubject(),
                entity.getBody(),
                entity.getSentAt(),
                entity.getNoteId()
        );
    }
}
