package com.pacsonmusicschool.backend.user.account;
import com.pacsonmusicschool.backend.user.account.DTOs.AccountBaseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AccountMapper {
    // All Account fields.
    AccountBaseDTO toResponseDTO(Account account);
}
