package org.example.orm.config;

import java.time.*;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.LearningRequests.*;
import org.example.orm.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DemoData implements CommandLineRunner {
    private final AcademyRepositories r;
    private final LearningService learning;

    @Override
    @Transactional
    public void run(String... args) {
        if(r.users.count()!=0) return;

        User teacher = user("Ivan Petrov","teacher@academy.test",Role.TEACHER);
        User student = user("Anna Ivanova","student@academy.test",Role.STUDENT);
        user("Maria Smirnova","student2@academy.test",Role.STUDENT);

        org.example.orm.entity.Profile profile = new org.example.orm.entity.Profile();
        profile.setUser(teacher);
        profile.setBio("Java and Hibernate teacher");
        r.profiles.save(profile);

        Category category = new Category();
        category.setName("Programming");
        r.categories.save(category);

        Tag tag = new Tag();
        tag.setName("Hibernate");
        r.tags.save(tag);

        Course course = new Course();
        course.setTitle("Hibernate Basics");
        course.setDescription("Practical course on ORM and JPA");
        course.setCategory(category);
        course.setTeacher(teacher);
        course.setDuration("4 weeks");
        course.setStartDate(LocalDate.now());
        course.getTags().add(tag);
        r.courses.save(course);

        Module module = new Module();
        module.setCourse(course);
        module.setTitle("Introduction to ORM");
        module.setOrderIndex(1);
        module.setDescription("Entities and repositories");
        r.modules.save(module);
        course.getModules().add(module);

        Lesson lesson = new Lesson();
        lesson.setModule(module);
        lesson.setTitle("JPA Entity");
        lesson.setContent("Entity mapping and primary keys");
        r.lessons.save(lesson);
        module.getLessons().add(lesson);

        Module secondModule = new Module();
        secondModule.setCourse(course);
        secondModule.setTitle("Entity Relationships");
        secondModule.setOrderIndex(2);
        r.modules.save(secondModule);
        course.getModules().add(secondModule);

        Lesson secondLesson = new Lesson();
        secondLesson.setModule(secondModule);
        secondLesson.setTitle("Lazy Loading");
        secondLesson.setContent("Transactions and lazy relationships");
        r.lessons.save(secondLesson);
        secondModule.getLessons().add(secondLesson);

        Assignment assignment = new Assignment();
        assignment.setLesson(lesson);
        assignment.setTitle("Create an entity");
        assignment.setDescription("Implement a JPA entity with a generated ID");
        assignment.setDueDate(LocalDate.now().plusDays(30));
        assignment.setMaxScore(100);
        r.assignments.save(assignment);
        lesson.getAssignments().add(assignment);

        Quiz quiz = new Quiz();
        quiz.setModule(module);
        quiz.setTitle("ORM Knowledge Test");
        quiz.setTimeLimit(15);
        r.quizzes.save(quiz);

        Question question = new Question();
        question.setQuiz(quiz);
        question.setText("Which annotation marks a JPA entity?");
        question.setType(QuestionType.SINGLE_CHOICE);
        r.questions.save(question);
        quiz.getQuestions().add(question);

        AnswerOption correct = option(question,"@Entity",true);
        option(question,"@Service",false);

        LessonSchedule schedule = new LessonSchedule();
        schedule.setLesson(lesson);
        schedule.setStartAt(LocalDateTime.now().plusDays(1));
        schedule.setEndAt(schedule.getStartAt().plusHours(1));
        r.schedules.save(schedule);

        learning.enroll(course.getId(),student.getId());

        var work = learning.submit(assignment.getId(),
            new WorkInput(student.getId(),"Example JPA entity implementation"));
        learning.grade((Long)work.get("id"),new GradeInput(teacher.getId(),95,"Good work"));

        learning.takeQuiz(quiz.getId(),
            new QuizInput(student.getId(),java.util.Map.of(question.getId(),Set.of(correct.getId()))));

        learning.progress(lesson.getId(),new ProgressInput(student.getId(),true));
        learning.review(course.getId(),new ReviewInput(student.getId(),5,"Useful course"));
    }

    private User user(String name,String email,Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        return r.users.save(user);
    }

    private AnswerOption option(Question question,String text,boolean correct) {
        AnswerOption option = new AnswerOption();
        option.setQuestion(question);
        option.setText(text);
        option.setCorrect(correct);
        r.options.save(option);
        question.getOptions().add(option);
        return option;
    }
}