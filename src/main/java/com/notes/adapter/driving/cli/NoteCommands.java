package com.notes.adapter.driving.cli;

import com.notes.app.port.driven.NoteRepository;
import com.notes.app.port.driving.*;
import com.notes.domain.Note;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

import java.util.List;
import java.util.Optional;

@ShellComponent
public class NoteCommands {

    private final CreateNoteUseCase createNoteUseCase;
    private final GetNoteUseCase getNoteUseCase;
    private final GetAllNotesUseCase getAllNotesUseCase;
    private final GetAllNoteSummariesUseCase getAllNoteSummariesUseCase;
    private final UpdateNoteUseCase updateNoteUseCase;
    private final DeleteNoteUseCase deleteNoteUseCase;

    public NoteCommands(CreateNoteUseCase createNoteUseCase,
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

    @ShellMethod(key = "note-create", value = "Create a new note")
    public String createNote(@ShellOption String title, @ShellOption String content) {
        Note note = createNoteUseCase.createNote(title, content);
        return formatNote(note) + "\n✓ Note created successfully";
    }

    @ShellMethod(key = "note-get", value = "Get a note by ID")
    public String getNote(@ShellOption String id) {
        Optional<Note> note = getNoteUseCase.getNoteById(id);
        return note.map(this::formatNote).orElse("Note not found");
    }

    @ShellMethod(key = "note-list", value = "List all notes")
    public String listNotes() {
        List<Note> notes = getAllNotesUseCase.getAllNotes();
        if (notes.isEmpty()) {
            return "No notes found";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Found %d note(s):\n\n", notes.size()));
        notes.forEach(note -> {
            sb.append(formatNote(note));
            sb.append("\n---\n");
        });
        return sb.toString();
    }

    @ShellMethod(key = "note-list-summaries", value = "List all note summaries (ID, title, and created date)")
    public String listNoteSummaries() {
        List<NoteRepository.NoteSummary> summaries = getAllNoteSummariesUseCase.getAllNoteSummaries();
        if (summaries.isEmpty()) {
            return "No notes found";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Found %d note(s):\n\n", summaries.size()));
        summaries.forEach(summary -> {
            sb.append(formatSummary(summary));
            sb.append("\n---\n");
        });
        return sb.toString();
    }

    @ShellMethod(key = "note-update", value = "Update a note")
    public String updateNote(@ShellOption String id, @ShellOption String title, @ShellOption String content) {
        Optional<Note> note = updateNoteUseCase.updateNote(id, title, content);
        return note.map(n -> formatNote(n) + "\n✓ Note updated successfully")
                   .orElse("Note not found");
    }

    @ShellMethod(key = "note-delete", value = "Delete a note")
    public String deleteNote(@ShellOption String id) {
        boolean deleted = deleteNoteUseCase.deleteNote(id);
        return deleted ? "✓ Note deleted successfully" : "Note not found";
    }

    private String formatNote(Note note) {
        return String.format("""
                ID: %s
                Title: %s
                Content: %s
                Created: %s
                Updated: %s""",
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getCreatedAt(),
                note.getUpdatedAt());
    }

    private String formatSummary(NoteRepository.NoteSummary summary) {
        return String.format("""
                ID: %s
                Title: %s
                Created: %s""",
                summary.getId(),
                summary.getTitle(),
                summary.getCreatedAt());
    }
}