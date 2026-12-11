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

    public PracticeSessionController(PracticeSessionService service) { this.service = service; }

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
}
