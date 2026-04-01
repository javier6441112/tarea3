package org.example.empresa.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "secret_messages")
public class SecretMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String token;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String encryptedText;

    @Column(nullable = false, length = 100)
    private String iv;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User owner;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
