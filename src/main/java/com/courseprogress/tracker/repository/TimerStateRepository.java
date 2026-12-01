package com.courseprogress.tracker.repository;

import com.courseprogress.tracker.entity.TimerState;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TimerStateRepository extends JpaRepository<TimerState, Long> {

    @Query("SELECT t FROM TimerState t JOIN FETCH t.course LEFT JOIN FETCH t.topic")
    Optional<TimerState> findActiveWithDetails();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TimerState t")
    Optional<TimerState> findActiveForUpdate();
}
