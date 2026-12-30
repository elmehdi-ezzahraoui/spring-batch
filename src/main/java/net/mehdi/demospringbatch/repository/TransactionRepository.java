package net.mehdi.demospringbatch.repository;

import net.mehdi.demospringbatch.domain.AccountTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<AccountTransaction,String> {
}
