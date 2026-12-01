package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.CourseModule;
import com.courseprogress.tracker.entity.ProgressMode;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.repository.CourseModuleRepository;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.TopicRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Deliberately NOT @Transactional: a test transaction keeps the Hibernate session open
 * across the request and hides LazyInitializationException (open-in-view is disabled).
 * Only the course created here is removed afterwards (modules/topics cascade in the DB).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TopicControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseModuleRepository moduleRepository;

    @Autowired
    private TopicRepository topicRepository;

    private Long courseId;

    @AfterEach
    void cleanUp() {
        if (courseId != null) {
            courseRepository.deleteById(courseId);
        }
    }

    @Test
    void editTopic_settingWeightOutsideTransaction_savesAndRedirectsToCourse() throws Exception {
        Course course = courseRepository.save(new Course("Weighted regression", null, ProgressMode.WEIGHTED));
        courseId = course.getId();
        CourseModule module = moduleRepository.save(new CourseModule(course, "Module", null, 1));
        Topic topic = topicRepository.save(new Topic(module, "Topic", null, null, 1));

        mockMvc.perform(post("/topics/{id}/edit", topic.getId())
                        .with(user("alice"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("title", "Topic")
                        .param("description", "")
                        .param("weight", "2.5")
                        .param("status", "NOT_STARTED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/courses/" + courseId));

        assertThat(topicRepository.findById(topic.getId()).orElseThrow().getWeight())
                .isEqualByComparingTo(new BigDecimal("2.5"));
    }
}
