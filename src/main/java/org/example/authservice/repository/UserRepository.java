package org.example.authservice.repository;

import org.example.authservice.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// JPA repo for User entity
@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findUserByIdentifier(String identifier);
}
