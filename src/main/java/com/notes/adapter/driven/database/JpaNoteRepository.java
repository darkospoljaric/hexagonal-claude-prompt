package com.notes.adapter.driven.database;

import com.notes.app.port.driven.NoteRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface JpaNoteRepository extends JpaRepository<NoteEntity, String> {

    @Query("SELECT n.id as id, n.title as title, n.createdAt as createdAt FROM NoteEntity n")
    List<NoteRepository.NoteSummary> findAllNoteSummaries();

}