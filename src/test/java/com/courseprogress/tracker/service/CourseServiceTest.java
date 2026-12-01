package com.courseprogress.tracker.service;

import com.courseprogress.tracker.dto.CourseDetailView;
import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.dto.ModuleForm;
import com.courseprogress.tracker.dto.TopicForm;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.CourseModule;
import com.courseprogress.tracker.entity.ProgressMode;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.entity.TopicStatus;
import com.courseprogress.tracker.exception.ResourceNotFoundException;
import com.courseprogress.tracker.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CourseServiceTest {

    @Autowired
    private CourseService courseService;

    @Autowired
    private ModuleService moduleService;

    @Autowired
    private TopicService topicService;

    @Autowired
    private CourseRepository courseRepository;

    @Test
    void createAndRetrieveCourseHierarchy() {
        CourseForm courseForm = new CourseForm();
        courseForm.setName("Algorithms");
        courseForm.setDescription("Core CS");
        courseForm.setProgressMode(ProgressMode.EQUAL);
        Course course = courseService.createCourse(courseForm);

        ModuleForm m1 = new ModuleForm();
        m1.setTitle("Sorting");
        CourseModule mod1 = moduleService.createModule(course.getId(), m1);

        ModuleForm m2 = new ModuleForm();
        m2.setTitle("Graphs");
        CourseModule mod2 = moduleService.createModule(course.getId(), m2);

        TopicForm t1 = new TopicForm();
        t1.setTitle("Merge Sort");
        t1.setWeight(new BigDecimal("2.50"));
        Topic topic1 = topicService.createTopic(mod1.getId(), t1);

        CourseDetailView detail = courseService.getCourseDetail(course.getId());
        assertThat(detail.course().getName()).isEqualTo("Algorithms");
        assertThat(detail.modules()).extracting(CourseModule::getTitle)
                .containsExactly("Sorting", "Graphs");
        assertThat(detail.topicsByModuleId().get(mod1.getId()))
                .extracting(Topic::getTitle)
                .containsExactly("Merge Sort");
        assertThat(detail.topicsByModuleId().get(mod2.getId())).isEmpty();
        assertThat(topic1.getStatus()).isEqualTo(TopicStatus.NOT_STARTED);
    }

    @Test
    void moveModuleAndTopic_reordersSiblingsDeterministically() {
        CourseForm courseForm = new CourseForm();
        courseForm.setName("Databases");
        Course course = courseService.createCourse(courseForm);

        ModuleForm m1 = new ModuleForm();
        m1.setTitle("SQL");
        CourseModule mod1 = moduleService.createModule(course.getId(), m1);

        ModuleForm m2 = new ModuleForm();
        m2.setTitle("Indexing");
        CourseModule mod2 = moduleService.createModule(course.getId(), m2);

        moduleService.moveModule(mod2.getId(), -1);
        List<CourseModule> reorderedModules = courseService.getCourseDetail(course.getId()).modules();
        assertThat(reorderedModules).extracting(CourseModule::getTitle)
                .containsExactly("Indexing", "SQL");

        TopicForm t1 = new TopicForm();
        t1.setTitle("B-Trees");
        Topic topic1 = topicService.createTopic(mod1.getId(), t1);

        TopicForm t2 = new TopicForm();
        t2.setTitle("Hash Indexes");
        Topic topic2 = topicService.createTopic(mod1.getId(), t2);

        topicService.moveTopic(topic2.getId(), -1);
        List<Topic> reorderedTopics = courseService.getCourseDetail(course.getId())
                .topicsByModuleId().get(mod1.getId());
        assertThat(reorderedTopics).extracting(Topic::getTitle)
                .containsExactly("Hash Indexes", "B-Trees");
        assertThat(topic1.getId()).isNotNull();
    }

    @Test
    void switchProgressMode_preservesTopicStatusAndWeight() {
        CourseForm courseForm = new CourseForm();
        courseForm.setName("OS");
        courseForm.setProgressMode(ProgressMode.EQUAL);
        Course course = courseService.createCourse(courseForm);

        ModuleForm m1 = new ModuleForm();
        m1.setTitle("Processes");
        CourseModule mod = moduleService.createModule(course.getId(), m1);

        TopicForm t1 = new TopicForm();
        t1.setTitle("Scheduling");
        t1.setWeight(new BigDecimal("3.00"));
        Topic topic = topicService.createTopic(mod.getId(), t1);
        topicService.updateTopicStatus(topic.getId(), TopicStatus.COMPLETED);

        CourseForm updateForm = new CourseForm();
        updateForm.setName("OS");
        updateForm.setProgressMode(ProgressMode.WEIGHTED);
        courseService.updateCourse(course.getId(), updateForm);

        Topic reloaded = topicService.getTopic(topic.getId());
        assertThat(reloaded.getStatus()).isEqualTo(TopicStatus.COMPLETED);
        assertThat(reloaded.getWeight()).isEqualByComparingTo("3.00");
    }

    @Test
    void toggleArchiveAndDeleteCourse() {
        CourseForm courseForm = new CourseForm();
        courseForm.setName("Networks");
        Course course = courseService.createCourse(courseForm);

        Course archived = courseService.toggleArchive(course.getId());
        assertThat(archived.isArchived()).isTrue();

        courseService.deleteCourse(course.getId());
        assertThat(courseRepository.findById(course.getId())).isEmpty();
        assertThatThrownBy(() -> courseService.getCourse(course.getId()))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
