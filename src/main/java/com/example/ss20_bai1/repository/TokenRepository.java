package com.example.ss20_bai1.repository;


import com.example.ss20_bai1.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByTokenValue(String tokenValue);
    List<Token> findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(Long employeeId);
}
