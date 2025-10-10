package com.notes.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class EmailNotification {
    private final String id;
    private final String recipient;
    private final String subject;
    private final String body;
    private final LocalDateTime sentAt;
    private final String noteId;

    public EmailNotification(String id, String recipient, String subject, String body, LocalDateTime sentAt, String noteId) {
        this.id = id;
        this.recipient = recipient;
        this.subject = subject;
        this.body = body;
        this.sentAt = sentAt;
        this.noteId = noteId;
    }

    public String getId() {
        return id;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public String getNoteId() {
        return noteId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmailNotification that = (EmailNotification) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "EmailNotification{" +
                "id='" + id + '\'' +
                ", recipient='" + recipient + '\'' +
                ", subject='" + subject + '\'' +
                ", body='" + body + '\'' +
                ", sentAt=" + sentAt +
                ", noteId='" + noteId + '\'' +
                '}';
    }
}
