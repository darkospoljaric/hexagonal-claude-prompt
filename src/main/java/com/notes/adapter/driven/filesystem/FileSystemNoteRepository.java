package com.notes.adapter.driven.filesystem;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.notes.app.port.driven.NoteRepository;
import com.notes.domain.Note;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileSystemNoteRepository implements NoteRepository {

    private final Path storageDirectory;
    private final ObjectMapper objectMapper;

    public FileSystemNoteRepository(String storageDirectory) {
        this.storageDirectory = Paths.get(storageDirectory);
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        createStorageDirectory();
    }

    private void createStorageDirectory() {
        try {
            if (!Files.exists(storageDirectory)) {
                Files.createDirectories(storageDirectory);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to create storage directory", e);
        }
    }

    @Override
    public List<NoteSummary> findAllSummaries() {
        return findAll().stream()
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
        try {
            Path filePath = storageDirectory.resolve(note.getId() + ".json");
            objectMapper.writeValue(filePath.toFile(), note);
            return note;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save note", e);
        }
    }

    @Override
    public Optional<Note> findById(String id) {
        try {
            Path filePath = storageDirectory.resolve(id + ".json");
            if (!Files.exists(filePath)) {
                return Optional.empty();
            }
            Note note = objectMapper.readValue(filePath.toFile(), Note.class);
            return Optional.of(note);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read note", e);
        }
    }

    @Override
    public List<Note> findAll() {
        try {
            List<Note> notes = new ArrayList<>();
            try (Stream<Path> paths = Files.list(storageDirectory)) {
                paths.filter(path -> path.toString().endsWith(".json"))
                     .forEach(path -> {
                         try {
                             Note note = objectMapper.readValue(path.toFile(), Note.class);
                             notes.add(note);
                         } catch (IOException e) {
                             throw new RuntimeException("Failed to read note from file: " + path, e);
                         }
                     });
            }
            return notes;
        } catch (IOException e) {
            throw new RuntimeException("Failed to list notes", e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        try {
            Path filePath = storageDirectory.resolve(id + ".json");
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete note", e);
        }
    }
}