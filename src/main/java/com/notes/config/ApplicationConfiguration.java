package com.notes.config;

import com.notes.adapter.driven.filesystem.FileSystemNoteRepository;
import com.notes.adapter.driven.memory.InMemoryNoteRepository;
import com.notes.app.port.driven.NoteRepository;
import com.notes.app.port.driving.*;
import com.notes.app.service.NoteService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfiguration {

    @Value("${notes.storage.type:filesystem}")
    private String storageType;

    @Value("${notes.storage.directory:./notes-data}")
    private String storageDirectory;

    @Bean
    public NoteRepository noteRepository() {
        return "memory".equalsIgnoreCase(storageType)
                ? new InMemoryNoteRepository()
                : new FileSystemNoteRepository(storageDirectory);
    }

    @Bean
    public NoteService noteService(NoteRepository noteRepository) {
        return new NoteService(noteRepository);
    }

    @Bean
    public CreateNoteUseCase createNoteUseCase(NoteService noteService) {
        return noteService;
    }

    @Bean
    public GetNoteUseCase getNoteUseCase(NoteService noteService) {
        return noteService;
    }

    @Bean
    public GetAllNotesUseCase getAllNotesUseCase(NoteService noteService) {
        return noteService;
    }

    @Bean
    public UpdateNoteUseCase updateNoteUseCase(NoteService noteService) {
        return noteService;
    }

    @Bean
    public DeleteNoteUseCase deleteNoteUseCase(NoteService noteService) {
        return noteService;
    }
}