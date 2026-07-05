package com.careerhub.user.repository;

import com.careerhub.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * User Repository
 * 
 * SYSTEM DESIGN NOTE:
 * Spring Data JPA generates the SQL for us. We just declare the method signature.
 * 
 * findByEmail → SELECT * FROM users WHERE email = ?
 * existsByEmail → SELECT COUNT(*) > 0 FROM users WHERE email = ?
 * 
 * No SQL, no implementation needed. Spring scans the method name and generates it.
 * This is the Repository Pattern in action.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
