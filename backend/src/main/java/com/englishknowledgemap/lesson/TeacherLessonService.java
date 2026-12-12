package com.englishknowledgemap.lesson;

import com.englishknowledgemap.auth.User;
import com.englishknowledgemap.auth.UserRepository;
import com.englishknowledgemap.error.ApiException;
import com.englishknowledgemap.group.StudyGroupRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeacherLessonService {
    private final UserRepository users;
    private final StudyGroupRepository groups;
    private final LessonRepository lessons;
    private final LessonAssignmentRepository assignments;
    private final QuizQuestionRepository quizQuestions;

    public TeacherLessonService(UserRepository users, StudyGroupRepository groups, LessonRepository lessons,
            LessonAssignmentRepository assignments, QuizQuestionRepository quizQuestions) {
        this.users = users;
        this.groups = groups;
        this.lessons = lessons;
        this.assignments = assignments;
        this.quizQuestions = quizQuestions;
    }

    @Transactional
    public TeacherLessonDtos.Published publish(String teacherEmail, TeacherLessonDtos.Publish request) {
        long teacherId = users.findByEmail(teacherEmail)
                .filter(account -> account.getRole() == User.Role.TEACHER)
                .map(User::getId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "TEACHER_REQUIRED",
                        "A teacher account is required"));
        TeacherLessonDtos.Assignment assignment = request.assignment();
        validateAssignment(teacherId, assignment);

        String id = UUID.randomUUID().toString();
        List<QuizQuestion> questions = quiz(id, request.questions());
        Instant publishedAt = Instant.now();
        String title = request.title().strip();
        String description = request.description() == null ? "" : request.description().strip();
        lessons.saveAndFlush(Lesson.publishedQuiz(id, teacherId, title, description, questions.size(), publishedAt));
        quizQuestions.saveAll(questions);
        assignments.save(new LessonAssignment(id, assignment.groupId(), assignment.studentId(), publishedAt));
        return new TeacherLessonDtos.Published(id, title, publishedAt, questions.size());
    }

    private void validateAssignment(long teacherId, TeacherLessonDtos.Assignment assignment) {
        Long groupId = assignment.groupId();
        Long studentId = assignment.studentId();
        if ((groupId == null) == (studentId == null)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_ASSIGNMENT",
                    "Provide exactly one groupId or studentId");
        }

        boolean allowed = groupId != null
                ? groups.existsByIdAndTeacherId(groupId, teacherId)
                : groups.hasStudent(teacherId, studentId)
                    && users.findById(studentId).map(account -> account.getRole() == User.Role.STUDENT).orElse(false);
        if (!allowed) {
            throw new ApiException(HttpStatus.NOT_FOUND, "RECIPIENT_NOT_FOUND", "Lesson recipient not found");
        }
    }

    private static List<QuizQuestion> quiz(String lessonId, List<TeacherLessonDtos.Question> questions) {
        List<QuizQuestion> quiz = new ArrayList<>(questions.size());
        for (int i = 0; i < questions.size(); i++) {
            TeacherLessonDtos.Question question = questions.get(i);
            int correct = question.correctOptionPosition();
            if (correct > question.options().size()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_CORRECT_OPTION",
                        "The correct option is out of range for question " + (i + 1));
            }
            quiz.add(new QuizQuestion(lessonId, i + 1, question.text().strip(),
                    question.options().stream().map(String::strip).toList(), correct));
        }
        return quiz;
    }
}
