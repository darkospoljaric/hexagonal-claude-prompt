package com.notes.app.service;

import com.notes.app.port.driven.NoteRepository;
import com.notes.app.port.driving.*;
import com.notes.domain.Note;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class NoteService implements CreateNoteUseCase, GetNoteUseCase, GetAllNotesUseCase,
                                      UpdateNoteUseCase, DeleteNoteUseCase {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Override
    public Note createNote(String title, String content) {
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        Note note = new Note(id, title, content, now, now);
        return noteRepository.save(note);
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