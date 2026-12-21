package com.pacsonmusicschool.backend.user.account;
import com.pacsonmusicschool.backend.user.account.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
}
