package net.mehdi.demospringbatch;

import net.mehdi.demospringbatch.domain.BankAccount;
import net.mehdi.demospringbatch.enums.AccountType;
import net.mehdi.demospringbatch.repository.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;

@SpringBootApplication
public class DemoSpringBatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoSpringBatchApplication.class, args);
    }


    @Bean
    CommandLineRunner start(AccountRepository accountRepository){
        return args -> {
            accountRepository.save(BankAccount.builder().id("A001").balance(BigDecimal.valueOf(12000)).createdAt(Instant.now()).customerId("C1").type(AccountType.CURRENT).currency("MAD").build());
            accountRepository.save(BankAccount.builder().id("A002").balance(BigDecimal.valueOf(1000)).createdAt(Instant.now()).customerId("C1").type(AccountType.CURRENT).currency("MAD").build());
        };
    }
}
