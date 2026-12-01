package com.courseprogress.tracker.repository;

import com.courseprogress.tracker.entity.StudySession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {

    @Query("SELECT s FROM StudySession s JOIN FETCH s.course LEFT JOIN FETCH s.topic ORDER BY s.startedAt DESC, s.id DESC")
    List<StudySession> findAllWithCourseAndTopicOrderByStartedAtDesc();

    @Query("SELECT s FROM StudySession s JOIN FETCH s.course LEFT JOIN FETCH s.topic WHERE s.id = :id")
    Optional<StudySession> findByIdWithCourseAndTopic(Long id);

    @Query("SELECT COALESCE(SUM(s.durationSeconds), 0) FROM StudySession s")
    long sumTotalDurationSeconds();

    @Query("SELECT COALESCE(SUM(s.durationSeconds), 0) FROM StudySession s WHERE s.startedAt >= :start AND s.startedAt < :end")
    long sumDurationSecondsBetween(@Param("start") Instant start, @Param("end") Instant end);
}
