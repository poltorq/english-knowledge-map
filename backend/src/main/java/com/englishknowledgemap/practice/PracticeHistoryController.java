package com.englishknowledgemap.practice;

import com.englishknowledgemap.web.CurrentStudent;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/practice/history")
public class PracticeHistoryController {
    private final PracticeCompletionService service;

    public PracticeHistoryController(PracticeCompletionService service) { this.service = service; }

    @GetMapping
    PracticeDtos.History history(Principal principal) {
        return service.history(CurrentStudent.required(principal));
    }

    @GetMapping("/{sessionId}")
    PracticeDtos.HistoryDetails details(Principal principal, @PathVariable String sessionId) {
        return service.historyDetails(CurrentStudent.required(principal), sessionId);
    }
}
