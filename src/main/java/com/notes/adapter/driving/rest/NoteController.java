package com.notes.adapter.driving.rest;

import com.notes.app.port.driven.NoteRepository;
import com.notes.app.port.driving.*;
import com.notes.domain.Note;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final CreateNoteUseCase createNoteUseCase;
    private final GetNoteUseCase getNoteUseCase;
    private final GetAllNotesUseCase getAllNotesUseCase;
    private final GetAllNoteSummariesUseCase getAllNoteSummariesUseCase;
    private final UpdateNoteUseCase updateNoteUseCase;
    private final DeleteNoteUseCase deleteNoteUseCase;

    public NoteController(CreateNoteUseCase createNoteUseCase,
                         GetNoteUseCase getNoteUseCase,
                         GetAllNotesUseCase getAllNotesUseCase,
                         GetAllNoteSummariesUseCase getAllNoteSummariesUseCase,
                         UpdateNoteUseCase updateNoteUseCase,
                         DeleteNoteUseCase deleteNoteUseCase) {
        this.createNoteUseCase = createNoteUseCase;
        this.getNoteUseCase = getNoteUseCase;
        this.getAllNotesUseCase = getAllNotesUseCase;
        this.getAllNoteSummariesUseCase = getAllNoteSummariesUseCase;
        this.updateNoteUseCase = updateNoteUseCase;
        this.deleteNoteUseCase = deleteNoteUseCase;
    }

    @PostMapping
    public ResponseEntity<Note> createNote(@RequestBody CreateNoteRequest request) {
        Note note = createNoteUseCase.createNote(request.title(), request.content());
        return ResponseEntity.ok(note);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Note> getNote(@PathVariable String id) {
        return getNoteUseCase.getNoteById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Note>> getAllNotes() {
        List<Note> notes = getAllNotesUseCase.getAllNotes();
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/summaries")
    public ResponseEntity<List<NoteRepository.NoteSummary>> getAllNoteSummaries() {
        List<NoteRepository.NoteSummary> summaries = getAllNoteSummariesUseCase.getAllNoteSummaries();
        return ResponseEntity.ok(summaries);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Note> updateNote(@PathVariable String id, @RequestBody UpdateNoteRequest request) {
        return updateNoteUseCase.updateNote(id, request.title(), request.content())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable String id) {
        boolean deleted = deleteNoteUseCase.deleteNote(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}

record CreateNoteRequest(String title, String content) {}
record UpdateNoteRequest(String title, String content) {}