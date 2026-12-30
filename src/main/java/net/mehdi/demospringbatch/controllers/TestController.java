package net.mehdi.demospringbatch.controllers;

import net.mehdi.demospringbatch.domain.AccountTransaction;
import net.mehdi.demospringbatch.domain.BankAccount;
import net.mehdi.demospringbatch.repository.AccountRepository;
import net.mehdi.demospringbatch.repository.TransactionRepository;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
public class TestController {
    private JobOperator jobOperator;
    private Job sequentialJob;
    private Job parallelJob;
    private Job complexJob;
    private AccountRepository accountRepository;
    private TransactionRepository transactionRepository;

    public TestController(JobOperator jobOperator, Job sequentialJob, Job parallelJob, Job complexJob, AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.jobOperator = jobOperator;
        this.sequentialJob = sequentialJob;
        this.parallelJob = parallelJob;
        this.complexJob = complexJob;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }
    @GetMapping("/startSequentialJob")
    public Map<String, Object> startSequentialJob() throws Exception {
        var params = new JobParametersBuilder().addDate("date", new Date()).toJobParameters();
        JobExecution jobExecution = jobOperator.start(sequentialJob, params);
        if (!jobExecution.getStatus().equals(BatchStatus.COMPLETED)){
            throw new RuntimeException("Job failure "+ jobExecution.getExitStatus());
        }
        return Map.of("job", sequentialJob.getName(), "id", jobExecution.getId(), "status", jobExecution.getStatus());
    }

    @GetMapping("/startParallelJob")
    public Map<String, Object> startParallelJob() throws Exception {
        var params = new JobParametersBuilder().addDate("date", new Date()).toJobParameters();
        JobExecution jobExecution = jobOperator.start(parallelJob, params);
        if (!jobExecution.getStatus().equals(BatchStatus.COMPLETED)){
            throw new RuntimeException("Job failure "+ jobExecution.getExitStatus());
        }
        return Map.of("job", parallelJob.getName(), "id", jobExecution.getId(), "status", jobExecution.getStatus());
    }

    @GetMapping("/startComplexJob")
    public Map<String, Object> startComplexJob() throws Exception {
        var params = new JobParametersBuilder().addDate("date", new Date()).toJobParameters();
        JobExecution jobExecution = jobOperator.start(complexJob, params);
        if (!jobExecution.getStatus().equals(BatchStatus.COMPLETED)){
            throw new RuntimeException("Job failure "+ jobExecution.getExitStatus());
        }
        return Map.of("job", complexJob.getName(), "id", jobExecution.getId(), "status", jobExecution.getStatus());
    }

}
