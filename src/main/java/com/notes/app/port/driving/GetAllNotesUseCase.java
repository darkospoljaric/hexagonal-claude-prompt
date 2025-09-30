package com.notes.app.port.driving;

import com.notes.domain.Note;

import java.util.List;

public interface GetAllNotesUseCase {
    List<Note> getAllNotes();
}