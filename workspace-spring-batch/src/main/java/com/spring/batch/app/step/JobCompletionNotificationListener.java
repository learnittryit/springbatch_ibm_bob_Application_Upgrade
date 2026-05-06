package com.spring.batch.app.step;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;


public class JobCompletionNotificationListener implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution jobExecution) {
        System.out.println("Job Starts");
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        System.out.println("Job Ends");
    }
}
