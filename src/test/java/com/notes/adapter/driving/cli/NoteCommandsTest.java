package com.notes.adapter.driving.cli;

import com.notes.app.port.driven.NoteRepository;
import com.notes.app.port.driving.*;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NoteCommandsTest {

    @Mock
    private CreateNoteUseCase createNoteUseCase;

    @Mock
    private GetNoteUseCase getNoteUseCase;

    @Mock
    private GetAllNotesUseCase getAllNotesUseCase;

    @Mock
    private GetAllNoteSummariesUseCase getAllNoteSummariesUseCase;

    @Mock
    private UpdateNoteUseCase updateNoteUseCase;

    @Mock
    private DeleteNoteUseCase deleteNoteUseCase;

    private NoteCommands noteCommands;

    @BeforeEach
    void setUp() {
        noteCommands = new NoteCommands(
                createNoteUseCase,
                getNoteUseCase,
                getAllNotesUseCase,
                getAllNoteSummariesUseCase,
                updateNoteUseCase,
                deleteNoteUseCase
        );
    }

    @Test
    void createNote_shouldReturnSuccessMessage() {
        // Given
        Note note = new Note("123", "Test Title", "Test Content", LocalDateTime.now(), LocalDateTime.now());
        when(createNoteUseCase.createNote(any(), any())).thenReturn(note);

        // When
        String result = noteCommands.createNote("Test Title", "Test Content");

        // Then
        assertNotNull(result);
        assertTrue(result.contains("123"));
        assertTrue(result.contains("Test Title"));
        assertTrue(result.contains("Note created successfully"));
    }

    @Test
    void getNote_shouldReturnNoteDetails_whenNoteExists() {
        // Given
        String id = "123";
        Note note = new Note(id, "Test Title", "Test Content", LocalDateTime.now(), LocalDateTime.now());
        when(getNoteUseCase.getNoteById(id)).thenReturn(Optional.of(note));

        // When
        String result = noteCommands.getNote(id);

        // Then
        assertNotNull(result);
        assertTrue(result.contains("123"));
        assertTrue(result.contains("Test Title"));
        assertTrue(result.contains("Test Content"));
    }

    @Test
    void getNote_shouldReturnNotFoundMessage_whenNoteDoesNotExist() {
        // Given
        String id = "nonexistent";
        when(getNoteUseCase.getNoteById(id)).thenReturn(Optional.empty());

        // When
        String result = noteCommands.getNote(id);

        // Then
        assertEquals("Note not found", result);
    }

    @Test
    void listNotes_shouldReturnAllNotes() {
        // Given
        List<Note> notes = List.of(
                new Note("1", "Title1", "Content1", LocalDateTime.now(), LocalDateTime.now()),
                new Note("2", "Title2", "Content2", LocalDateTime.now(), LocalDateTime.now())
        );
        when(getAllNotesUseCase.getAllNotes()).thenReturn(notes);

        // When
        String result = noteCommands.listNotes();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("Found 2 note(s)"));
        assertTrue(result.contains("Title1"));
        assertTrue(result.contains("Title2"));
    }

    @Test
    void listNotes_shouldReturnEmptyMessage_whenNoNotesExist() {
        // Given
        when(getAllNotesUseCase.getAllNotes()).thenReturn(List.of());

        // When
        String result = noteCommands.listNotes();

        // Then
        assertEquals("No notes found", result);
    }

    @Test
    void updateNote_shouldReturnSuccessMessage_whenNoteExists() {
        // Given
        String id = "123";
        Note updatedNote = new Note(id, "Updated Title", "Updated Content",
                LocalDateTime.now().minusDays(1), LocalDateTime.now());
        when(updateNoteUseCase.updateNote(eq(id), any(), any())).thenReturn(Optional.of(updatedNote));

        // When
        String result = noteCommands.updateNote(id, "Updated Title", "Updated Content");

        // Then
        assertNotNull(result);
        assertTrue(result.contains("123"));
        assertTrue(result.contains("Updated Title"));
        assertTrue(result.contains("Note updated successfully"));
    }

    @Test
    void updateNote_shouldReturnNotFoundMessage_whenNoteDoesNotExist() {
        // Given
        String id = "nonexistent";
        when(updateNoteUseCase.updateNote(eq(id), any(), any())).thenReturn(Optional.empty());

        // When
        String result = noteCommands.updateNote(id, "Title", "Content");

        // Then
        assertEquals("Note not found", result);
    }

    @Test
    void deleteNote_shouldReturnSuccessMessage_whenNoteIsDeleted() {
        // Given
        String id = "123";
        when(deleteNoteUseCase.deleteNote(id)).thenReturn(true);

        // When
        String result = noteCommands.deleteNote(id);

        // Then
        assertEquals("✓ Note deleted successfully", result);
    }

    @Test
    void deleteNote_shouldReturnNotFoundMessage_whenNoteDoesNotExist() {
        // Given
        String id = "nonexistent";
        when(deleteNoteUseCase.deleteNote(id)).thenReturn(false);

        // When
        String result = noteCommands.deleteNote(id);

        // Then
        assertEquals("Note not found", result);
    }

    @Test
    void listNoteSummaries_shouldReturnAllSummaries() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        List<NoteRepository.NoteSummary> summaries = List.of(
                createNoteSummary("1", "Title1", now),
                createNoteSummary("2", "Title2", now)
        );
        when(getAllNoteSummariesUseCase.getAllNoteSummaries()).thenReturn(summaries);

        // When
        String result = noteCommands.listNoteSummaries();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("Found 2 note(s)"));
        assertTrue(result.contains("Title1"));
        assertTrue(result.contains("Title2"));
        assertFalse(result.contains("Content")); // Summaries should not contain content
    }

    @Test
    void listNoteSummaries_shouldReturnEmptyMessage_whenNoNotesExist() {
        // Given
        when(getAllNoteSummariesUseCase.getAllNoteSummaries()).thenReturn(List.of());

        // When
        String result = noteCommands.listNoteSummaries();

        // Then
        assertEquals("No notes found", result);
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