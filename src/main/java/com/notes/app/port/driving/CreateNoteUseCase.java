package com.notes.app.port.driving;

import com.notes.domain.Note;

public interface CreateNoteUseCase {
    Note createNote(String title, String content);
}