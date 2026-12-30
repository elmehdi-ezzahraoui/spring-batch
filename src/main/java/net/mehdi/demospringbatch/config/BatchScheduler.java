package net.mehdi.demospringbatch.config;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class BatchScheduler {

    private final JobOperator jobOperator;
    private final Job complexJob;

    public BatchScheduler(
            JobOperator jobOperator,
            @Qualifier("complexJob") Job complexJob) {
        this.jobOperator = jobOperator;
        this.complexJob = complexJob;
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "Africa/Casablanca")
    public void startJob() throws Exception {

        var params = new JobParametersBuilder()
                .addDate("date", new Date())
                .toJobParameters();

        JobExecution execution =
                jobOperator.start(complexJob, params);

        System.out.println("Job : " + complexJob.getName());
        System.out.println("ID : " + execution.getId());
        System.out.println("Status : " + execution.getStatus());
    }
}