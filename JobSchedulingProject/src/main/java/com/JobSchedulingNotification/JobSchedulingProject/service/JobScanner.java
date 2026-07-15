package com.JobSchedulingNotification.JobSchedulingProject.service;

import com.JobSchedulingNotification.JobSchedulingProject.constants.JobStatus;
import com.JobSchedulingNotification.JobSchedulingProject.entity.Job;
import com.JobSchedulingNotification.JobSchedulingProject.entity.JobExecutionHistory;
import com.JobSchedulingNotification.JobSchedulingProject.repository.JobExecutionHistoryRepository;
import com.JobSchedulingNotification.JobSchedulingProject.repository.JobRepository;
import com.JobSchedulingNotification.JobSchedulingProject.util.CronUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;

import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobScanner {

    private final JobRepository jobRepository;
    private final JobExecutionHistoryRepository jobExecutionHistoryRepository;
    private final WebHookService webHookService;
    private final CronUtils cronUtils;

    private static final String REQUEST_ID_KEY = "requestId";

    @Scheduled(fixedRate = 60000)
    //@SchedulerLock(name = "JobScannerLock",lockAtMostFor = "5m", lockAtLeastFor = "30s")
    public void scanAndExecute(){
        String cronTraceId = "CRON-" + UUID.randomUUID().toString().substring(0, 8);
        MDC.put(REQUEST_ID_KEY, cronTraceId);

        try {
            //log.info("Cron Job Started");

            LocalDateTime now = LocalDateTime.now();
            List<Job> jobs = jobRepository.findDueJobs(now);

            for (Job job : jobs) {
                int claimed = jobRepository.claimJob(job.getId(), now);

                if (claimed == 0) {
                    log.info("Job {} was claimed by another server. Skipping.", job.getId());
                    continue;
                }


                log.info("Successfully claimed Job {}. Executing webhook: {}", job.getId(), job.getWebHookUrl());

                JobExecutionHistory history = new JobExecutionHistory();
                history.setJobId(job.getId());
                history.setExectuedAt(LocalDateTime.now());

                try {
                    log.info("PAUSING FOR 15 SECONDS - GO CHECK YOUR DATABASE NOW!");
                    Thread.sleep(15000);

                    webHookService.send(job.getWebHookUrl(), "Job Triggered " + job.getName());

                    history.setStatus(JobStatus.Success);
                    history.setResponse("Notification Sent");

                    job.setStatus(JobStatus.Success);
                    job.setRetryCount(0);
                    job.setNextRunTime(cronUtils.getExecutionTime(job.getCronExpression()));

                } catch (Exception e) {
                    history.setResponse(e.getMessage());
                    log.error("Job {} failed", job.getId(), e);

                    if (job.getRetryCount() < job.getMaxRetries()) {
                        history.setStatus(JobStatus.Retry_Scheduled);
                        job.setStatus(JobStatus.Retry_Scheduled);
                        job.setRetryCount(job.getRetryCount() + 1);
                        job.setNextRunTime(LocalDateTime.now().plusMinutes(2L * job.getRetryCount()));
                    } else {
                        history.setStatus(JobStatus.Failed);
                        job.setStatus(JobStatus.Failed);
                        job.setActive(false);
                    }
                }

                jobExecutionHistoryRepository.save(history);
                jobRepository.save(job);
            }

        } finally {
            MDC.remove(REQUEST_ID_KEY);
        }
    }
}