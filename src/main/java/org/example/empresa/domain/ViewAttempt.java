package org.example.empresa.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "view_attempts")
public class ViewAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "secret_message_id")
    private SecretMessage secretMessage;

    @ManyToOne(optional = false)
    @JoinColumn(name = "viewer_id")
    private User viewer;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String originalText;

    @Column(nullable = false)
    private LocalDateTime attemptedAt;
}
