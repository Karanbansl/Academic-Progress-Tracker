package com.courseprogress.tracker.repository;

import com.courseprogress.tracker.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface TopicRepository extends JpaRepository<Topic, Long> {

    List<Topic> findByModuleIdOrderByOrderIndexAscIdAsc(Long moduleId);

    @Query("SELECT t FROM Topic t WHERE t.module.course.id = :courseId ORDER BY t.module.orderIndex ASC, t.orderIndex ASC, t.id ASC")
    List<Topic> findAllByCourseIdOrdered(@Param("courseId") Long courseId);

    @Query("SELECT t FROM Topic t JOIN FETCH t.module m WHERE m.course.id IN :courseIds")
    List<Topic> findAllByCourseIdIn(@Param("courseIds") Collection<Long> courseIds);

    @Query("SELECT COALESCE(MAX(t.orderIndex), 0) FROM Topic t WHERE t.module.id = :moduleId")
    int findMaxOrderIndexByModuleId(@Param("moduleId") Long moduleId);

    boolean existsByIdAndModuleCourseId(Long id, Long courseId);

    @Query("SELECT t FROM Topic t JOIN FETCH t.module m JOIN FETCH m.course c ORDER BY c.name ASC, m.orderIndex ASC, t.orderIndex ASC, t.id ASC")
    List<Topic> findAllWithModuleAndCourse();
}
