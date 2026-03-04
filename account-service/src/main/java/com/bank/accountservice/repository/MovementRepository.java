package com.bank.accountservice.repository;

import com.bank.accountservice.model.entity.Movement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MovementRepository extends JpaRepository<Movement, Long> {

    List<Movement> findByAccountId(Long accountId);

    List<Movement> findByAccountIdAndDateBetween(Long accountId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT m FROM Movement m JOIN m.account a WHERE a.clientId = :clientId AND m.date BETWEEN :startDate AND :endDate ORDER BY m.date DESC")
    List<Movement> findByClientIdAndDateBetween(
            @Param("clientId") String clientId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
