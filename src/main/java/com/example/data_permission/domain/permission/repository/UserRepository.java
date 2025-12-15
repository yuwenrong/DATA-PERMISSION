package com.example.data_permission.domain.permission.repository;

import com.example.data_permission.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    
    boolean existsByUsername(String username);
    
    @Query("SELECT DISTINCT r.roleCode FROM User u " +
           "JOIN u.roles r " +
           "WHERE u.id = :userId " +
           "AND u.status = 'ACTIVE' " +
           "AND r.enabled = true")
    Set<String> findActiveRoleCodesByUserId(@Param("userId") Long userId);
    
    @Query("SELECT u FROM User u " +
           "LEFT JOIN FETCH u.roles " +
           "WHERE u.id = :userId")
    Optional<User> findByIdWithRoles(@Param("userId") Long userId);
}