package com.notes.app.port.driven;

import com.notes.domain.EmailNotification;

public interface EmailNotificationRepository {
    EmailNotification save(EmailNotification emailNotification);
}
