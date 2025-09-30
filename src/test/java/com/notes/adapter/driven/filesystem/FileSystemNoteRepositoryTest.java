package com.notes.adapter.driven.filesystem;

import com.notes.domain.Note;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FileSystemNoteRepositoryTest {

    @TempDir
    Path tempDir;

    private FileSystemNoteRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FileSystemNoteRepository(tempDir.toString());
    }

    @Test
    void save_shouldPersistNoteToFileSystem() throws IOException {
        // Given
        Note note = new Note("123", "Test Title", "Test Content", LocalDateTime.now(), LocalDateTime.now());

        // When
        Note savedNote = repository.save(note);

        // Then
        assertNotNull(savedNote);
        assertEquals(note.getId(), savedNote.getId());
        assertTrue(Files.exists(tempDir.resolve("123.json")));
    }

    @Test
    void findById_shouldReturnNote_whenNoteExists() {
        // Given
        Note note = new Note("123", "Test Title", "Test Content", LocalDateTime.now(), LocalDateTime.now());
        repository.save(note);

        // When
        Optional<Note> result = repository.findById("123");

        // Then
        assertTrue(result.isPresent());
        assertEquals("123", result.get().getId());
        assertEquals("Test Title", result.get().getTitle());
        assertEquals("Test Content", result.get().getContent());
    }

    @Test
    void findById_shouldReturnEmpty_whenNoteDoesNotExist() {
        // When
        Optional<Note> result = repository.findById("nonexistent");

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void findAll_shouldReturnAllNotes() {
        // Given
        Note note1 = new Note("1", "Title1", "Content1", LocalDateTime.now(), LocalDateTime.now());
        Note note2 = new Note("2", "Title2", "Content2", LocalDateTime.now(), LocalDateTime.now());
        repository.save(note1);
        repository.save(note2);

        // When
        List<Note> result = repository.findAll();

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(n -> n.getId().equals("1")));
        assertTrue(result.stream().anyMatch(n -> n.getId().equals("2")));
    }

    @Test
    void findAll_shouldReturnEmptyList_whenNoNotesExist() {
        // When
        List<Note> result = repository.findAll();

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void deleteById_shouldRemoveNote_whenNoteExists() throws IOException {
        // Given
        Note note = new Note("123", "Test Title", "Test Content", LocalDateTime.now(), LocalDateTime.now());
        repository.save(note);
        assertTrue(Files.exists(tempDir.resolve("123.json")));

        // When
        boolean deleted = repository.deleteById("123");

        // Then
        assertTrue(deleted);
        assertFalse(Files.exists(tempDir.resolve("123.json")));
    }

    @Test
    void deleteById_shouldReturnFalse_whenNoteDoesNotExist() {
        // When
        boolean deleted = repository.deleteById("nonexistent");

        // Then
        assertFalse(deleted);
    }

    @Test
    void save_shouldUpdateExistingNote() {
        // Given
        LocalDateTime createdAt = LocalDateTime.now().minusDays(1);
        Note originalNote = new Note("123", "Original Title", "Original Content", createdAt, createdAt);
        repository.save(originalNote);

        // When
        Note updatedNote = new Note("123", "Updated Title", "Updated Content", createdAt, LocalDateTime.now());
        repository.save(updatedNote);

        // Then
        Optional<Note> result = repository.findById("123");
        assertTrue(result.isPresent());
        assertEquals("Updated Title", result.get().getTitle());
        assertEquals("Updated Content", result.get().getContent());
        assertEquals(createdAt, result.get().getCreatedAt());
    }
}