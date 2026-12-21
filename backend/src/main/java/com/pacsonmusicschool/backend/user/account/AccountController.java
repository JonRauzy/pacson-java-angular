package com.pacsonmusicschool.backend.user.account;


import com.pacsonmusicschool.backend.user.account.DTOs.AccountBaseDTO;
import com.pacsonmusicschool.backend.user.account.DTOs.AccountRequestDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

    private final AccountService service;

    // Constructor.
    public AccountController(AccountService service){
        this.service = service;
    }


    // GET ALL ACCOUNT (list of accounts) SIMPLE
    // GET ALL ACCOUNT (list of accounts) WITH RELATIONAL DATABSE (usefull?)

    // GET ACCOUNT BY ID (id)

    // GET ALL ACTIVE ACCOUNT
    // GET ALL INACTIVE ACCOUNT

    // GET ACCOUNT BY ROLE(string)

    // SET INACTIVE ACCOUNT(id)

    // SET ACTIVE ACCOUNT (id)

    // CREATE ACCOUNT (object)
    // POST
    @PostMapping("/create")
    public ResponseEntity<AccountBaseDTO>createAccount(@Valid @RequestBody AccountRequestDTO accountDTO){
        AccountBaseDTO newAccount = service.createAccount(accountDTO);
        // ResponseEntity.created(...)  => HTTP status 201 Created
        // URI.create("/api/v1/user/" + created.getId()) => E.g. /api/v1/user/42
        //.body(created) JSON DTO object.
        return ResponseEntity.created(URI.create("/api/v1/user/" + newAccount.getId())).body(newAccount);
    }

    // UPDATE ACCOUNT (object)


}
