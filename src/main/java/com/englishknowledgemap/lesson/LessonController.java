package com.englishknowledgemap.lesson;

import com.englishknowledgemap.web.CurrentStudent;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/lessons")
public class LessonController {
    private final LessonService service;

    public LessonController(LessonService service) { this.service = service; }

    @GetMapping
    LessonDtos.ListResponse list(Principal principal,
            @RequestParam(defaultValue = "ALL") String source,
            @RequestParam(defaultValue = "") String search) {
        return service.list(CurrentStudent.required(principal), source, search);
    }

    @GetMapping("/{lessonId}")
    LessonDtos.Details get(Principal principal, @PathVariable String lessonId) {
        return service.get(CurrentStudent.required(principal), lessonId);
    }
}
