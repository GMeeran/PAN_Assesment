package com.example.pan.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "cards",
    indexes = {
        @Index(name = "idx_pan_hash", columnList = "panHash", unique = true),
        @Index(name = "idx_last4_hash", columnList = "last4Hash")
    })
@Getter
@Setter
@NoArgsConstructor
public class CardEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;


  @Column(nullable=false)
  private String cardholderName;


  // Encryption payload
  @Column(nullable=false, length=48)
  private String ivB64;


  @Column(nullable=false, length=512)
  private String ctB64;


  // Searchable indexes (unreadable)
  @Column(nullable=false, length=64, unique=true)
  private String panHash;


  @Column(nullable=false, length=64)
  private String last4Hash;


  @CreationTimestamp
  @Column(nullable=false, updatable=false)
  private Instant createdAt;
}