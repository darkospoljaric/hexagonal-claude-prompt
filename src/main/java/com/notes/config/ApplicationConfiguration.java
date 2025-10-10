package com.notes.config;

import com.notes.adapter.driven.database.DatabaseEmailNotificationRepository;
import com.notes.adapter.driven.database.DatabaseNoteRepository;
import com.notes.adapter.driven.database.JpaEmailNotificationRepository;
import com.notes.adapter.driven.database.JpaNoteRepository;
import com.notes.adapter.driven.filesystem.FileSystemNoteRepository;
import com.notes.adapter.driven.memory.InMemoryNoteRepository;
import com.notes.app.port.driven.EmailNotificationRepository;
import com.notes.app.port.driven.NoteRepository;
import com.notes.app.port.driving.*;
import com.notes.app.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.notes.adapter.driven.database")
public class ApplicationConfiguration {

    @Value("${notes.storage.type:filesystem}")
    private String storageType;

    @Value("${notes.storage.directory:./notes-data}")
    private String storageDirectory;

    @Autowired(required = false)
    private JpaNoteRepository jpaNoteRepository;

    @Autowired
    private JpaEmailNotificationRepository jpaEmailNotificationRepository;

    @Bean
    public NoteRepository noteRepository() {
        if ("memory".equalsIgnoreCase(storageType)) {
            return new InMemoryNoteRepository();
        } else if ("database".equalsIgnoreCase(storageType)) {
            if (jpaNoteRepository == null) {
                throw new IllegalStateException("Database storage requested but JPA is not configured");
            }
            return new DatabaseNoteRepository(jpaNoteRepository);
        } else {
            return new FileSystemNoteRepository(storageDirectory);
        }
    }

    @Bean
    public EmailNotificationRepository emailNotificationRepository() {
        return new DatabaseEmailNotificationRepository(jpaEmailNotificationRepository);
    }

    @Bean
    public NoteService noteService(NoteRepository noteRepository, EmailNotificationRepository emailNotificationRepository) {
        return new NoteService(noteRepository, emailNotificationRepository);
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

    @Bean
    public GetAllNoteSummariesUseCase getAllNoteSummariesUseCase(NoteService noteService) {
        return noteService;
    }
}