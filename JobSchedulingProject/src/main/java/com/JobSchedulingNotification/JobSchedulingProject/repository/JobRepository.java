package com.JobSchedulingNotification.JobSchedulingProject.repository;

import com.JobSchedulingNotification.JobSchedulingProject.entity.Job;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface JobRepository extends JpaRepository<Job,Long> {
    @Query("SELECT j FROM Job j WHERE j.active = true AND j.nextRunTime <= :now AND j.status != 'Processing'")
    List<Job> findDueJobs(@Param("now") LocalDateTime now);

    @Modifying
    @Transactional
    @Query("UPDATE Job j SET j.status = 'Processing' WHERE j.id = :id AND j.status != 'Processing' AND j.nextRunTime <= :now")
    int claimJob(@Param("id") Long id, @Param("now") LocalDateTime now);
}
