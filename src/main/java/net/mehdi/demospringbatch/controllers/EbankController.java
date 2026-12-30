package net.mehdi.demospringbatch.controllers;

import net.mehdi.demospringbatch.domain.AccountTransaction;
import net.mehdi.demospringbatch.domain.BankAccount;
import net.mehdi.demospringbatch.repository.AccountRepository;
import net.mehdi.demospringbatch.repository.TransactionRepository;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.JobRestartException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
public class EbankController {
    private JobOperator jobOperator;
    private Job trasactionsJob;
    private AccountRepository accountRepository;
    private TransactionRepository transactionRepository;

    public EbankController(JobOperator jobOperator, Job trasactionsJob, AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.jobOperator = jobOperator;
        this.trasactionsJob = trasactionsJob;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }
    @GetMapping("/startJob")
    public Map<String, Object> startJob() throws Exception {
        var params = new JobParametersBuilder().addDate("date", new Date()).toJobParameters();
        JobExecution jobExecution = jobOperator.start(trasactionsJob, params);
        if (!jobExecution.getStatus().equals(BatchStatus.COMPLETED)){
            throw new RuntimeException("Job failure "+ jobExecution.getExitStatus());
        }
        return Map.of("job", trasactionsJob.getName(), "id", jobExecution.getId(), "status", jobExecution.getStatus());
    }
    @GetMapping("/accounts")
    public List<BankAccount> allAccounts(){
        return accountRepository.findAll();
    }
    @GetMapping("/transactions")
    public List<AccountTransaction> allTransactions(){
        return transactionRepository.findAll();
    }
}
