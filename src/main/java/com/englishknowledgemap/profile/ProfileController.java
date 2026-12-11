package com.englishknowledgemap.profile;

import com.englishknowledgemap.web.CurrentStudent;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {

    private final ProfileService service;

    public ProfileController(ProfileService service) {
        this.service = service;
    }

    @GetMapping
    ProfileDtos.Response get(Principal principal) {
        return service.get(CurrentStudent.required(principal));
    }

    @PatchMapping
    ProfileDtos.Response updatePersonal(
            Principal principal, @Valid @RequestBody ProfileDtos.PersonalUpdate update) {
        return service.updatePersonal(CurrentStudent.required(principal), update);
    }

    @PatchMapping("/learning")
    ProfileDtos.Response updateLearning(
            Principal principal, @RequestBody ProfileDtos.LearningUpdate update) {
        return service.updateLearning(CurrentStudent.required(principal), update);
    }

    @PatchMapping("/notifications")
    ProfileDtos.Response updateNotifications(
            Principal principal, @RequestBody ProfileDtos.NotificationUpdate update) {
        return service.updateNotifications(CurrentStudent.required(principal), update);
    }

    @DeleteMapping
    void delete(Principal principal) {
        CurrentStudent.required(principal);
        service.rejectDeletion();
    }
}
