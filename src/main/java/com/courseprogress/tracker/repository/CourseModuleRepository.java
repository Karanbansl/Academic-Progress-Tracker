package com.courseprogress.tracker.repository;

import com.courseprogress.tracker.entity.CourseModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {

    List<CourseModule> findByCourseIdOrderByOrderIndexAscIdAsc(Long courseId);

    @Query("SELECT COALESCE(MAX(m.orderIndex), 0) FROM CourseModule m WHERE m.course.id = :courseId")
    int findMaxOrderIndexByCourseId(@Param("courseId") Long courseId);
}
