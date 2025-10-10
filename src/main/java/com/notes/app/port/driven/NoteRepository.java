package com.notes.app.port.driven;

import com.notes.domain.Note;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NoteRepository {

    interface NoteSummary {
        String getId();
        String getTitle();
        LocalDateTime getCreatedAt();
    }

    Note save(Note note);
    Optional<Note> findById(String id);
    List<Note> findAll();
    List<NoteSummary> findAllSummaries();
    boolean deleteById(String id);
}