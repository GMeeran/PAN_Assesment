package com.example.pan.repository;

import com.example.pan.entity.CardEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<CardEntity, Long> {
  Optional<CardEntity> findByPanHash(String panHash);
  List<CardEntity> findByLast4Hash(String last4Hash);
}
