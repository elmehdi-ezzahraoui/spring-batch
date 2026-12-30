package net.mehdi.demospringbatch.repository;

import net.mehdi.demospringbatch.domain.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<BankAccount,String> {
}
