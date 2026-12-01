package com.courseprogress.tracker.repository;

import com.courseprogress.tracker.entity.AcademicTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AcademicTaskRepository extends JpaRepository<AcademicTask, Long> {

    @Query("SELECT t FROM AcademicTask t JOIN FETCH t.course ORDER BY t.dueAt ASC, t.id ASC")
    List<AcademicTask> findAllWithCourseOrderByDueAtAsc();

    @Query("SELECT t FROM AcademicTask t JOIN FETCH t.course WHERE t.id = :id")
    Optional<AcademicTask> findByIdWithCourse(Long id);
}
