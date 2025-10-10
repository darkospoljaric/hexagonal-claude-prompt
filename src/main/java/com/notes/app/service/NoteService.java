package com.notes.app.service;

import com.notes.app.port.driven.EmailNotificationRepository;
import com.notes.app.port.driven.NoteRepository;
import com.notes.app.port.driving.*;
import com.notes.domain.EmailNotification;
import com.notes.domain.Note;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class NoteService implements CreateNoteUseCase, GetNoteUseCase, GetAllNotesUseCase,
        UpdateNoteUseCase, DeleteNoteUseCase, GetAllNoteSummariesUseCase {

    private final NoteRepository noteRepository;
    private final EmailNotificationRepository emailNotificationRepository;

    public NoteService(NoteRepository noteRepository, EmailNotificationRepository emailNotificationRepository) {
        this.noteRepository = noteRepository;
        this.emailNotificationRepository = emailNotificationRepository;
    }

    @Override
//    @Transactional
    public Note createNote(String title, String content) {
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        Note note = new Note(id, title, content, now, now);
        Note savedNote = noteRepository.save(note);

        EmailNotification email = createEmail(title, content, now, savedNote);
        emailNotificationRepository.save(email);

        return savedNote;
    }

    private static EmailNotification createEmail(String title, String content, LocalDateTime now, Note savedNote) {
        String emailId = UUID.randomUUID().toString();
        String recipient = "user@example.com";
        String subject = "New Note Created: " + title;
        String body = "A new note has been created.\n\nTitle: " + title + "\nContent: " + content;
        return new EmailNotification(emailId, recipient, subject, body, now, savedNote.getId());
    }

    @Override
    public Optional<Note> getNoteById(String id) {
        return noteRepository.findById(id);
    }

    @Override
    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }

    @Override
    public List<NoteRepository.NoteSummary> getAllNoteSummaries() {
        return noteRepository.findAllSummaries();
    }

    @Override
    public Optional<Note> updateNote(String id, String title, String content) {
        Optional<Note> existingNote = noteRepository.findById(id);
        if (existingNote.isEmpty()) {
            return Optional.empty();
        }
        Note originalNote = existingNote.get();
        Note updatedNote = new Note(
                id,
                title,
                content,
                originalNote.getCreatedAt(),
                LocalDateTime.now()
        );
        return Optional.of(noteRepository.save(updatedNote));
    }

    @Override
    public boolean deleteNote(String id) {
        return noteRepository.deleteById(id);
    }
}