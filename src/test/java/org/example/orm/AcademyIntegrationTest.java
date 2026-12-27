package org.example.orm;

import java.util.*;
import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;
import org.hibernate.LazyInitializationException;
import org.example.orm.config.DemoData;
import org.example.orm.dto.LearningRequests.*;
import org.example.orm.entity.*;
import org.example.orm.exception.ApiException;
import org.example.orm.service.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AcademyIntegrationTest {
    @Autowired AcademyRepositories r;
    @Autowired LearningService learning;
    @Autowired CourseService courseService;
    @Autowired MockMvc mvc;
    @Autowired EntityManager em;

    private Long courseId,studentId,student2Id,teacherId,assignmentId,quizId,lessonId;

    @BeforeEach
    void setup() {
        new DemoData(r,learning).run();
        courseId = r.courses.findAll().get(0).getId();
        assignmentId = r.assignments.findAll().get(0).getId();
        quizId = r.quizzes.findAll().get(0).getId();
        lessonId = r.lessons.findAll().stream()
            .filter(x -> x.getTitle().equals("JPA Entity")).findFirst().orElseThrow().getId();
        teacherId = userId("teacher@academy.test");
        studentId = userId("student@academy.test");
        student2Id = userId("student2@academy.test");
    }

    private Long userId(String email) {
        return r.users.findAll().stream()
            .filter(u -> u.getEmail().equals(email)).findFirst().orElseThrow().getId();
    }

    @Test
    void courseStructureRead() throws Exception {
        mvc.perform(get("/api/courses/"+courseId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Hibernate Basics"))
            .andExpect(jsonPath("$.modules.length()").value(2));
    }

    @Test
    void categoryCreate() throws Exception {
        mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Databases\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Databases"));
    }

    @Test
    void categoryUpdate() throws Exception {
        Long id = r.categories.findAll().get(0).getId();
        mvc.perform(put("/api/categories/"+id).contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Java Development\"}"))
            .andExpect(status().isOk());
        assertEquals("Java Development",r.categories.findById(id).orElseThrow().getName());
    }

    @Test
    void categoryDelete() throws Exception {
        Category c = new Category();
        c.setName("Temporary");
        Long id = r.categories.saveAndFlush(c).getId();

        mvc.perform(delete("/api/categories/"+id))
            .andExpect(status().isNoContent());
        assertFalse(r.categories.existsById(id));
    }

    @Test
    void courseNotFound() throws Exception {
        mvc.perform(get("/api/courses/999999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void invalidEmailRejected() throws Exception {
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Test\",\"email\":\"invalid\",\"role\":\"STUDENT\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void enrollmentCreated() {
        learning.enroll(courseId,student2Id);
        assertEquals(2,learning.students(courseId).size());
    }

    @Test
    void duplicateEnrollmentRejected() {
        assertThrows(ApiException.class,() -> learning.enroll(courseId,studentId));
    }

    @Test
    void enrollmentDeleted() {
        learning.enroll(courseId,student2Id);
        learning.unenroll(courseId,student2Id);
        assertTrue(learning.courses(student2Id).isEmpty());
    }

    @Test
    void teacherCannotEnrollAsStudent() {
        assertThrows(ApiException.class,() -> learning.enroll(courseId,teacherId));
    }

    @Test
    void assignmentSubmissionCreated() {
        learning.enroll(courseId,student2Id);
        learning.submit(assignmentId,new WorkInput(student2Id,"My solution"));
        assertEquals(2,learning.assignmentSubmissions(assignmentId).size());
    }

    @Test
    void duplicateSubmissionRejected() {
        assertThrows(ApiException.class,() ->
            learning.submit(assignmentId,new WorkInput(studentId,"Duplicate")));
    }

    @Test
    void assignmentGraded() {
        Long id = r.submissions.findByStudentId(studentId).get(0).getId();
        var result = learning.grade(id,new GradeInput(teacherId,80,"Good"));
        assertEquals(80,result.get("score"));
    }

    @Test
    void invalidGradeRejected() {
        Long id = r.submissions.findByStudentId(studentId).get(0).getId();
        assertThrows(ApiException.class,() ->
            learning.grade(id,new GradeInput(teacherId,101,"Invalid")));
    }

    @Test
    void quizPassed() {
        Quiz quiz = r.quizzes.findById(quizId).orElseThrow();
        Question q = quiz.getQuestions().get(0);
        Long option = q.getOptions().stream().filter(AnswerOption::isCorrect)
            .findFirst().orElseThrow().getId();

        var result = learning.takeQuiz(quizId,
            new QuizInput(studentId,Map.of(q.getId(),Set.of(option))));
        assertEquals(100,result.get("score"));
    }

    @Test
    void quizWrongAnswer() {
        var result = learning.takeQuiz(quizId,new QuizInput(studentId,Map.of()));
        assertEquals(0,result.get("score"));
    }

    @Test
    void quizDoesNotRevealCorrectAnswer() throws Exception {
        mvc.perform(get("/api/quizzes/"+quizId+"/take"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.questions[0].options[0].correct").doesNotExist());
    }

    @Test
    void reviewUpdated() {
        learning.review(courseId,new ReviewInput(studentId,4,"Updated"));
        assertEquals(4,learning.reviews(courseId).get(0).get("rating"));
    }

    @Test
    void progressUpdated() {
        var result = learning.progress(lessonId,new ProgressInput(studentId,false));
        assertEquals(false,result.get("completed"));
    }

    @Test
    void lazyLoadingAndTransactionalAccess() {
        em.flush();
        em.clear();

        Course course = r.courses.findById(courseId).orElseThrow();
        assertFalse(Hibernate.isInitialized(course.getModules()));

        em.clear();
        assertThrows(LazyInitializationException.class,() -> course.getModules().size());

        assertNotNull(courseService.get(courseId).get("modules"));
    }
}