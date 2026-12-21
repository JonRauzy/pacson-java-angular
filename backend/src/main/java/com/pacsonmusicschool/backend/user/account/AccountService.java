package com.pacsonmusicschool.backend.user.account;

import com.pacsonmusicschool.backend.user.account.AccountRepository;
import com.pacsonmusicschool.backend.user.account.DTOs.AccountBaseDTO;
import com.pacsonmusicschool.backend.user.account.DTOs.AccountRequestDTO;
import com.pacsonmusicschool.backend.user.account.DTOs.AccountDeepDTO;
import com.pacsonmusicschool.backend.user.account.AccountMapper;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.user.account.Role;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountService {

    private final AccountRepository repo;
    private final AccountMapper mapper;

    public AccountService(AccountRepository repo, AccountMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    // GET ALL ACCOUNT (list of accounts) SIMPLE
    public List<AccountBaseDTO> findAllAccounts() {
        List<Account> accounts = repo.findAll();
        return accounts.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    /*
    // GET ALL ACCOUNT (list of accounts) WITH RELATIONAL DATABSE (usefull?)
    public List<AccountDeepDTO> findAllDeepAccounts(){
        List<Account> accounts = repo.findAll();
        return accounts.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    // GET ACCOUNT BY ID (id)
    public AccountDeepDTO getAccountById(Long id){
        Account account = repo.findById(id).orElseThrow(()-> new NotFoundException("Account", id));
        return mapper.toDeepResponseDTO(account);
    }

    // GET ALL ACTIVE ACCOUNT
    public List<AccountBaseDTO> getActiveAccounts(){
        List<Account> accounts = repo.findByActive(true);
        return accounts.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }
    // GET ALL INACTIVE ACCOUNT
    public List<AccountBaseDTO> getActiveAccounts(){
        List<Account> accounts = repo.findByActive(false);
        return accounts.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    // GET ACCOUNT BY ROLE(string)
    public List<AccountBaseDTO> getAccountsByRole(Role role){
        List<Account> accounts = repo.findByRole(false);
        return accounts.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    // SET INACTIVE ACCOUNT(id)
    public AccountBaseDTO setAccountActive(id){
        Account account = repo.findById(id).orElseThrow(()-> new NotFoundException("Account", id));
        account.setActive(false);
        // in controller ResponseEntity.ok(body)
    }

    // SET ACTIVE ACCOUNT (id)
    public AccountBaseDTO setAccountActive(id){
        Account account = repo.findById(id).orElseThrow(()-> new NotFoundException("Account", id));
        account.setActive(false);
        // in controller ResponseEntity.ok(body)
    }




    // UPDATE ACCOUNT (object)
    */
    private Role parseRole(String str) {
        if (str == null) {
            return Role.STUDENT;
        }
        // is str is not a value of Role throw exception
        try {
            return Role.valueOf(str.toUpperCase());
        } catch (IllegalArgumentException _) {
            return Role.STUDENT;
        }
    }

    // CREATE ACCOUNT (object)
    public AccountBaseDTO createAccount(AccountRequestDTO accountDTO) {
        // Account.
        /*
          this.firstName = firstName;
        this.lastName = lastName;
        this.telephone = telephone;
        this.email = email;
        this.role = role;
        */
        Role role = this.parseRole(accountDTO.getRole());
        Account account = new Account(
                accountDTO.getFirstName(),
                accountDTO.getLastName(),
                accountDTO.getTelephone(),
                accountDTO.getEmail(),
                role);

        account.setCreatedAt(Instant.now());
        account.setActive(false);
        // == Privacy == //
        // Boolean PrivacyPolicyAcceptedAt.
        if (accountDTO.getPrivacyPolicyAcceptedAt()) {
            account.setPrivacyPolicyAcceptedAt(Instant.now());
            // TODO Implement Privacy Policy Version logic.
            account.setPrivacyPolicyVersion("1");
        }

        Account accountSaved = repo.save(account);
        return mapper.toResponseDTO(accountSaved);
    }
}
