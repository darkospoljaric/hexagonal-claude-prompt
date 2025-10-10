package com.notes.adapter.driven.database;

import com.notes.app.port.driven.NoteRepository;
import com.notes.domain.Note;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DatabaseNoteRepository implements NoteRepository {

    private final JpaNoteRepository jpaNoteRepository;

    public DatabaseNoteRepository(JpaNoteRepository jpaNoteRepository) {
        this.jpaNoteRepository = jpaNoteRepository;
    }

    @Override
    public List<NoteSummary> findAllSummaries() {
        return new ArrayList<>(jpaNoteRepository.findAllNoteSummaries());
    }

    @Override
    public Note save(Note note) {
        NoteEntity entity = NoteEntity.fromDomain(note);
        NoteEntity savedEntity = jpaNoteRepository.save(entity);
        return savedEntity.toDomain();
    }

    @Override
    public Optional<Note> findById(String id) {
        return jpaNoteRepository.findById(id)
                .map(NoteEntity::toDomain);
    }

    @Override
    public List<Note> findAll() {
        return jpaNoteRepository.findAll()
                .stream()
                .map(NoteEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean deleteById(String id) {
        if (jpaNoteRepository.existsById(id)) {
            jpaNoteRepository.deleteById(id);
            return true;
        }
        return false;
    }
}