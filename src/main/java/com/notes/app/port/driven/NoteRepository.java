package com.notes.app.port.driven;

import com.notes.domain.Note;

import java.util.List;
import java.util.Optional;

public interface NoteRepository {
    Note save(Note note);
    Optional<Note> findById(String id);
    List<Note> findAll();
    boolean deleteById(String id);
}