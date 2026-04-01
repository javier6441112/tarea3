package org.example.empresa.Repository;

import org.example.empresa.domain.User;
import org.example.empresa.domain.ViewAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ViewAttemptRepository extends JpaRepository<ViewAttempt, Long> {
    List<ViewAttempt> findByViewerOrderByAttemptedAtDesc(User viewer);
}