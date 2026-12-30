package net.mehdi.demospringbatch.config;

import jakarta.persistence.EntityManager;
import net.mehdi.demospringbatch.domain.AccountTransaction;
import net.mehdi.demospringbatch.domain.BankAccount;
import net.mehdi.demospringbatch.domain.CsvRow;
import net.mehdi.demospringbatch.enums.AccountType;
import net.mehdi.demospringbatch.enums.TransactionStatus;
import net.mehdi.demospringbatch.enums.TransactionType;
import net.mehdi.demospringbatch.repository.AccountRepository;
import net.mehdi.demospringbatch.repository.TransactionRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.web.SortArgumentResolver;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;

@Configuration
public class BatchConfig {

    private AccountRepository accountRepository;
    private EntityManager entityManager;

    public BatchConfig(AccountRepository accountRepository, EntityManager entityManager) {
        this.accountRepository = accountRepository;
        this.entityManager = entityManager;
    }

    @Bean
    public FlatFileItemReader<CsvRow> transactionFlatFileItemReader(){
        FlatFileItemReader<CsvRow> flatFileItemReader =
                new FlatFileItemReaderBuilder<CsvRow>()
                        .name("csvReader")
                        .resource(new ClassPathResource("transactions.csv"))
                        .linesToSkip(1)
                        .skippedLinesCallback(header->{
                            if(!CsvRow.HEADER.equals(header))
                                throw new IllegalArgumentException("CSV Header Incorrect");
                        })
                        .delimited().names(CsvRow.HEADER.split(","))
                        .fieldSetMapper(f->
                                CsvRow.builder()
                                        .id(f.readString("id"))
                                        .amount(f.readBigDecimal("amount"))
                                        .accountId(f.readString("accountId"))
                                        .currency(f.readString("currency"))
                                        .status(TransactionStatus.valueOf(f.readString("status")))
                                        .type(TransactionType.valueOf(f.readString("type")))
                                        .date(LocalDate.parse(f.readString("date")))
                                        .build())
                        .build();
        return flatFileItemReader;
    }
    @Bean
    public ItemProcessor<CsvRow, AccountTransaction> transactionItemProcessor(){
        return row -> {
            BankAccount bankAccount = accountRepository.findById(row.accountId())
                    .orElseThrow(()->new IllegalArgumentException(String.format("Account %s not found", row.accountId())));
            if(row.id().isBlank()||row.amount().signum()<0)
                throw new RuntimeException("Invalidate transaction");

            return new AccountTransaction(row, bankAccount);
        };
    }
    @Bean
    public ItemWriter<AccountTransaction> transactionItemWriter(){
        return chunk -> {
          for (AccountTransaction tx : chunk){
              entityManager.persist(tx);
              tx.getAccount().apply(tx);
          }
          entityManager.flush();
        };
    }
    @Bean
    public Step transactionLoaderStep(JobRepository jobRepository, PlatformTransactionManager transactionManager){
        return new StepBuilder("importStep",jobRepository)
                .<CsvRow, AccountTransaction>chunk(2)
                .transactionManager(transactionManager)
                .reader(transactionFlatFileItemReader())
                .processor(transactionItemProcessor())
                .writer(transactionItemWriter())
                .build();
    }
    @Bean
    public Job trasactionsJob(JobRepository jobRepository, Step transactionLoaderStep){
        return new JobBuilder("ebankJob",jobRepository).start(transactionLoaderStep).build();
    }
}
