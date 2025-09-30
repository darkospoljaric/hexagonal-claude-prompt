package com.notes.app.port.driving;

import com.notes.domain.Note;

import java.util.Optional;

public interface GetNoteUseCase {
    Optional<Note> getNoteById(String id);
}