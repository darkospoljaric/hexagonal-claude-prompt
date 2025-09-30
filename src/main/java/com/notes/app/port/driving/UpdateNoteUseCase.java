package com.notes.app.port.driving;

import com.notes.domain.Note;

import java.util.Optional;

public interface UpdateNoteUseCase {
    Optional<Note> updateNote(String id, String title, String content);
}