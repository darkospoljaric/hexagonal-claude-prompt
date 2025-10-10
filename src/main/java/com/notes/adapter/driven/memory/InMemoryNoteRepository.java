package com.notes.adapter.driven.memory;

import com.notes.app.port.driven.NoteRepository;
import com.notes.domain.Note;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryNoteRepository implements NoteRepository {

    private final Map<String, Note> storage = new ConcurrentHashMap<>();

    @Override
    public List<NoteSummary> findAllSummaries() {
        return storage.values().stream()
                .map(note -> new NoteSummary() {
                    @Override
                    public String getId() {
                        return note.getId();
                    }

                    @Override
                    public String getTitle() {
                        return note.getTitle();
                    }

                    @Override
                    public LocalDateTime getCreatedAt() {
                        return note.getCreatedAt();
                    }
                })
                .collect(Collectors.toList());
    }

    @Override
    public Note save(Note note) {
        storage.put(note.getId(), note);
        return note;
    }

    @Override
    public Optional<Note> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Note> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean deleteById(String id) {
        return storage.remove(id) != null;
    }
}