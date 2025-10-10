package com.notes.adapter.driving.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notes.app.port.driven.NoteRepository;
import com.notes.app.port.driving.*;
import com.notes.domain.Note;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NoteController.class)
class NoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateNoteUseCase createNoteUseCase;

    @MockBean
    private GetNoteUseCase getNoteUseCase;

    @MockBean
    private GetAllNotesUseCase getAllNotesUseCase;

    @MockBean
    private GetAllNoteSummariesUseCase getAllNoteSummariesUseCase;

    @MockBean
    private UpdateNoteUseCase updateNoteUseCase;

    @MockBean
    private DeleteNoteUseCase deleteNoteUseCase;

    @Test
    void createNote_shouldReturnCreatedNote() throws Exception {
        // Given
        CreateNoteRequest request = new CreateNoteRequest("Test Title", "Test Content");
        Note note = new Note("123", "Test Title", "Test Content", LocalDateTime.now(), LocalDateTime.now());
        when(createNoteUseCase.createNote(any(), any())).thenReturn(note);

        // When & Then
        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("123"))
                .andExpect(jsonPath("$.title").value("Test Title"))
                .andExpect(jsonPath("$.content").value("Test Content"));
    }

    @Test
    void getNote_shouldReturnNote_whenNoteExists() throws Exception {
        // Given
        String id = "123";
        Note note = new Note(id, "Test Title", "Test Content", LocalDateTime.now(), LocalDateTime.now());
        when(getNoteUseCase.getNoteById(id)).thenReturn(Optional.of(note));

        // When & Then
        mockMvc.perform(get("/api/notes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("123"))
                .andExpect(jsonPath("$.title").value("Test Title"))
                .andExpect(jsonPath("$.content").value("Test Content"));
    }

    @Test
    void getNote_shouldReturn404_whenNoteDoesNotExist() throws Exception {
        // Given
        String id = "nonexistent";
        when(getNoteUseCase.getNoteById(id)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/notes/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllNotes_shouldReturnListOfNotes() throws Exception {
        // Given
        List<Note> notes = List.of(
                new Note("1", "Title1", "Content1", LocalDateTime.now(), LocalDateTime.now()),
                new Note("2", "Title2", "Content2", LocalDateTime.now(), LocalDateTime.now())
        );
        when(getAllNotesUseCase.getAllNotes()).thenReturn(notes);

        // When & Then
        mockMvc.perform(get("/api/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].title").value("Title1"))
                .andExpect(jsonPath("$[1].id").value("2"))
                .andExpect(jsonPath("$[1].title").value("Title2"));
    }

    @Test
    void updateNote_shouldReturnUpdatedNote_whenNoteExists() throws Exception {
        // Given
        String id = "123";
        UpdateNoteRequest request = new UpdateNoteRequest("Updated Title", "Updated Content");
        Note updatedNote = new Note(id, "Updated Title", "Updated Content",
                LocalDateTime.now().minusDays(1), LocalDateTime.now());
        when(updateNoteUseCase.updateNote(eq(id), any(), any())).thenReturn(Optional.of(updatedNote));

        // When & Then
        mockMvc.perform(put("/api/notes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("123"))
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.content").value("Updated Content"));
    }

    @Test
    void updateNote_shouldReturn404_whenNoteDoesNotExist() throws Exception {
        // Given
        String id = "nonexistent";
        UpdateNoteRequest request = new UpdateNoteRequest("Updated Title", "Updated Content");
        when(updateNoteUseCase.updateNote(eq(id), any(), any())).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(put("/api/notes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteNote_shouldReturn204_whenNoteIsDeleted() throws Exception {
        // Given
        String id = "123";
        when(deleteNoteUseCase.deleteNote(id)).thenReturn(true);

        // When & Then
        mockMvc.perform(delete("/api/notes/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteNote_shouldReturn404_whenNoteDoesNotExist() throws Exception {
        // Given
        String id = "nonexistent";
        when(deleteNoteUseCase.deleteNote(id)).thenReturn(false);

        // When & Then
        mockMvc.perform(delete("/api/notes/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllNoteSummaries_shouldReturnListOfSummaries() throws Exception {
        // Given
        LocalDateTime now = LocalDateTime.now();
        List<NoteRepository.NoteSummary> summaries = List.of(
                createNoteSummary("1", "Title1", now),
                createNoteSummary("2", "Title2", now)
        );
        when(getAllNoteSummariesUseCase.getAllNoteSummaries()).thenReturn(summaries);

        // When & Then
        mockMvc.perform(get("/api/notes/summaries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].title").value("Title1"))
                .andExpect(jsonPath("$[1].id").value("2"))
                .andExpect(jsonPath("$[1].title").value("Title2"));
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