package com.vehiclerental.repository;

import com.vehiclerental.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRole(User.Role role);

    List<User> findByStatus(User.AccountStatus status);

    List<User> findByVerified(boolean verified);

    // Pass enum as @Param — safe for Hibernate 6
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countCustomers(@Param("role") User.Role role);

    @Query("SELECT u FROM User u WHERE u.role = :role ORDER BY u.createdAt DESC")
    List<User> findRecentCustomers(@Param("role") User.Role role);
}
