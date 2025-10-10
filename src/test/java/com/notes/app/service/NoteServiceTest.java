package com.notes.app.service;

import com.notes.app.port.driven.EmailNotificationRepository;
import com.notes.app.port.driven.NoteRepository;
import com.notes.domain.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private EmailNotificationRepository emailNotificationRepository;

    private NoteService noteService;

    @BeforeEach
    void setUp() {
        noteService = new NoteService(noteRepository, emailNotificationRepository);
    }

    @Test
    void createNote_shouldCreateAndSaveNote() {
        // Given
        String title = "Test Note";
        String content = "Test Content";
        Note savedNote = new Note("123", title, content, LocalDateTime.now(), LocalDateTime.now());
        when(noteRepository.save(any(Note.class))).thenReturn(savedNote);

        // When
        Note result = noteService.createNote(title, content);

        // Then
        assertNotNull(result);
        assertEquals(title, result.getTitle());
        assertEquals(content, result.getContent());
        verify(noteRepository).save(any(Note.class));
    }

    @Test
    void getNoteById_shouldReturnNote_whenNoteExists() {
        // Given
        String id = "123";
        Note note = new Note(id, "Title", "Content", LocalDateTime.now(), LocalDateTime.now());
        when(noteRepository.findById(id)).thenReturn(Optional.of(note));

        // When
        Optional<Note> result = noteService.getNoteById(id);

        // Then
        assertTrue(result.isPresent());
        assertEquals(id, result.get().getId());
        verify(noteRepository).findById(id);
    }

    @Test
    void getNoteById_shouldReturnEmpty_whenNoteDoesNotExist() {
        // Given
        String id = "nonexistent";
        when(noteRepository.findById(id)).thenReturn(Optional.empty());

        // When
        Optional<Note> result = noteService.getNoteById(id);

        // Then
        assertTrue(result.isEmpty());
        verify(noteRepository).findById(id);
    }

    @Test
    void getAllNotes_shouldReturnAllNotes() {
        // Given
        List<Note> notes = List.of(
                new Note("1", "Title1", "Content1", LocalDateTime.now(), LocalDateTime.now()),
                new Note("2", "Title2", "Content2", LocalDateTime.now(), LocalDateTime.now())
        );
        when(noteRepository.findAll()).thenReturn(notes);

        // When
        List<Note> result = noteService.getAllNotes();

        // Then
        assertEquals(2, result.size());
        verify(noteRepository).findAll();
    }

    @Test
    void updateNote_shouldUpdateAndReturnNote_whenNoteExists() {
        // Given
        String id = "123";
        String newTitle = "Updated Title";
        String newContent = "Updated Content";
        LocalDateTime createdAt = LocalDateTime.now().minusDays(1);
        Note existingNote = new Note(id, "Old Title", "Old Content", createdAt, createdAt);
        when(noteRepository.findById(id)).thenReturn(Optional.of(existingNote));
        when(noteRepository.save(any(Note.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Optional<Note> result = noteService.updateNote(id, newTitle, newContent);

        // Then
        assertTrue(result.isPresent());
        assertEquals(newTitle, result.get().getTitle());
        assertEquals(newContent, result.get().getContent());
        assertEquals(createdAt, result.get().getCreatedAt());
        assertNotEquals(createdAt, result.get().getUpdatedAt());
        verify(noteRepository).findById(id);
        verify(noteRepository).save(any(Note.class));
    }

    @Test
    void updateNote_shouldReturnEmpty_whenNoteDoesNotExist() {
        // Given
        String id = "nonexistent";
        when(noteRepository.findById(id)).thenReturn(Optional.empty());

        // When
        Optional<Note> result = noteService.updateNote(id, "Title", "Content");

        // Then
        assertTrue(result.isEmpty());
        verify(noteRepository).findById(id);
        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void deleteNote_shouldReturnTrue_whenNoteIsDeleted() {
        // Given
        String id = "123";
        when(noteRepository.deleteById(id)).thenReturn(true);

        // When
        boolean result = noteService.deleteNote(id);

        // Then
        assertTrue(result);
        verify(noteRepository).deleteById(id);
    }

    @Test
    void deleteNote_shouldReturnFalse_whenNoteDoesNotExist() {
        // Given
        String id = "nonexistent";
        when(noteRepository.deleteById(id)).thenReturn(false);

        // When
        boolean result = noteService.deleteNote(id);

        // Then
        assertFalse(result);
        verify(noteRepository).deleteById(id);
    }

    @Test
    void getAllNoteSummaries_shouldReturnAllSummaries() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        List<NoteRepository.NoteSummary> summaries = List.of(
                createNoteSummary("1", "Title1", now),
                createNoteSummary("2", "Title2", now)
        );
        when(noteRepository.findAllSummaries()).thenReturn(summaries);

        // When
        List<NoteRepository.NoteSummary> result = noteService.getAllNoteSummaries();

        // Then
        assertEquals(2, result.size());
        verify(noteRepository).findAllSummaries();
    }

    private NoteRepository.NoteSummary createNoteSummary(String id, String title, LocalDateTime createdAt) {
        return new NoteRepository.NoteSummary() {
            @Override
            public String getId() {
                return id;
            }

            @Override
            public String getTitle() {
                return title;
            }

            @Override
            public LocalDateTime getCreatedAt() {
                return createdAt;
            }
        };
    }
}