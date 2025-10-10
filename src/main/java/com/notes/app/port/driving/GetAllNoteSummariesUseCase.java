package com.notes.app.port.driving;

import com.notes.app.port.driven.NoteRepository;

import java.util.List;

public interface GetAllNoteSummariesUseCase {
    List<NoteRepository.NoteSummary> getAllNoteSummaries();
}
