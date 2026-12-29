package com.pacsonmusicschool.backend.user.account;


import com.pacsonmusicschool.backend.user.account.DTOs.AccountBaseDTO;
import com.pacsonmusicschool.backend.user.account.DTOs.AccountRequestDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

    private final AccountService service;

    // Constructor.
    public AccountController(AccountService service) {
        this.service = service;
    }

    // GET AUTHENTICATED ACCOUNT
    @GetMapping("/me")
    public ResponseEntity<Account> getAccount(@AuthenticationPrincipal Account account) {
        return ResponseEntity.ok(account);
    }

    // GET ALL ACCOUNT (list of accounts) SIMPLE
    @GetMapping
    public ResponseEntity<List<AccountBaseDTO>> findAllAccounts() {
        List<AccountBaseDTO> accounts = service.findAllAccounts();
        return ResponseEntity.ok().body(accounts);
    }

    // TOTO ? GET ALL ACCOUNT (list of accounts) WITH RELATIONAL DATABASE (usefull?)


    // GET BASE ACCOUNT BY ID (id)
    @GetMapping("/{id}")
    public ResponseEntity<AccountBaseDTO> findAccountById(@PathVariable Long id) {
        AccountBaseDTO account = service.findAccountById(id);
        return ResponseEntity.ok().body(account);
    }

    // GET ALL ACTIVE ACCOUNTS
    @GetMapping("/active")
    public ResponseEntity<List<AccountBaseDTO>> findActiveAccounts() {
        List<AccountBaseDTO> accounts = service.findActiveAccounts();
        return ResponseEntity.ok().body(accounts);
    }

    // GET ALL INACTIVE ACCOUNTS
    @GetMapping("/inactive")
    public ResponseEntity<List<AccountBaseDTO>> findInactiveAccounts() {
        List<AccountBaseDTO> accounts = service.findInactiveAccounts();
        return ResponseEntity.ok().body(accounts);
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<?> findAccountsByRole(@PathVariable String role) {
        List<AccountBaseDTO> accounts = service.findAccountsByRole(role);
        return ResponseEntity.ok().body(accounts);
    }

    // GET BASE ACCOUNT BY EMAIL
    @GetMapping("/email/{email}")
    public ResponseEntity<?> findAccountWithEmail(@PathVariable String email) {
        if (email == null || !email.matches("^[^@]+@[^@]+\\.[^@]+$")) {
            return ResponseEntity.badRequest().body("Invalid email " + email + ".");
        }
        AccountBaseDTO account = service.findAccountByEmail(email);
        return ResponseEntity.ok().body(account);
    }

    // CREATE ACCOUNT (object)
    /*
    Body to sent.
    {
        "firstName": String,
            "lastName": String,
            "email": String,
            "telephone": String,
            "password": String,
            "role": Role.STUDENT
            "privacyPolicyAcceptedAt": true,
            "privacyPolicyVersion": "1.0"
    }
    */
    @PostMapping()
    public ResponseEntity<AccountBaseDTO> createAccount(@Valid @RequestBody AccountRequestDTO accountDTO) {
        AccountBaseDTO newAccount = service.createAccount(accountDTO);
        // ResponseEntity.created(...)  => HTTP status 201 Created
        // URI.create("/api/v1/account/" + created.getId()) => E.g. /api/v1/account/42
        //.body(created) JSON DTO object.
        return ResponseEntity.created(URI.create("/api/v1/account/" + newAccount.getId())).body(newAccount);
    }

    // PUT UPDATE ACCOUNT
    @PutMapping()
    public ResponseEntity<AccountBaseDTO> updateAccount(@Valid @RequestBody AccountRequestDTO accountDTO) {
        AccountBaseDTO newAccount = service.updateAccount(accountDTO);
        // ResponseEntity.created(...)  => HTTP status 201 Created
        // URI.create("/api/v1/account/" + created.getId()) => E.g. /api/v1/account/42
        //.body(created) JSON DTO object.
        return ResponseEntity.ok(newAccount);
    }

    // PATCH SWITCH ACTIVE
    @PatchMapping()
    public ResponseEntity<?> switchAccountActive(@RequestParam Long id, @RequestParam Boolean active) {
        return service.switchAccountActive(id, active);
    }

    // PATCH SET ROLE
    @PatchMapping("/role")
    public ResponseEntity<AccountBaseDTO> setRole(@RequestParam Long id, @RequestParam String role) {
        return ResponseEntity.ok(service.setRole(id, role));
    }

}
