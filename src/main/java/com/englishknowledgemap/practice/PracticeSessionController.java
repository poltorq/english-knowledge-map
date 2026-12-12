package com.englishknowledgemap.practice;

import com.englishknowledgemap.web.CurrentStudent;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/practice/sessions")
public class PracticeSessionController {
    private final PracticeSessionService service;
    private final PracticeAnswerService answerService;
    private final PracticeCompletionService completionService;

    public PracticeSessionController(PracticeSessionService service, PracticeAnswerService answerService,
            PracticeCompletionService completionService) {
        this.service = service;
        this.answerService = answerService;
        this.completionService = completionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    PracticeDtos.Session create(Principal principal, @RequestBody PracticeDtos.CreateSession request) {
        return service.create(CurrentStudent.required(principal), request);
    }

    @GetMapping("/{sessionId}")
    PracticeDtos.Session get(Principal principal, @PathVariable String sessionId,
            @RequestParam(required = false) Integer position) {
        return service.get(CurrentStudent.required(principal), sessionId, position);
    }

    @PostMapping("/{sessionId}/exercises/{exerciseId}/hint")
    PracticeDtos.Hint hint(Principal principal, @PathVariable String sessionId,
            @PathVariable String exerciseId) {
        return answerService.hint(CurrentStudent.required(principal), sessionId, exerciseId);
    }

    @PostMapping("/{sessionId}/answers")
    PracticeDtos.AnswerResult answer(Principal principal, @PathVariable String sessionId,
            @RequestBody PracticeDtos.SubmitAnswer request) {
        return answerService.answer(CurrentStudent.required(principal), sessionId, request);
    }

    @PostMapping("/{sessionId}/complete")
    PracticeDtos.Completion complete(Principal principal, @PathVariable String sessionId) {
        return completionService.complete(CurrentStudent.required(principal), sessionId);
    }

    @PostMapping("/{sessionId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cancel(Principal principal, @PathVariable String sessionId) {
        completionService.cancel(CurrentStudent.required(principal), sessionId);
    }
}
