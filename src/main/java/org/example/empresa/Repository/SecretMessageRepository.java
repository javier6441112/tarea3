package org.example.empresa.Repository;

import org.example.empresa.domain.SecretMessage;
import org.example.empresa.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SecretMessageRepository extends JpaRepository<SecretMessage, Long> {
    Optional<SecretMessage> findByToken(String token);
    Optional<SecretMessage> findByTokenAndOwner(String token, User owner);
    List<SecretMessage> findByOwnerOrderByCreatedAtDesc(User owner);
}
