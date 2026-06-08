package com.btvn.ss20ex4.repository;

import com.btvn.ss20ex4.entity.StudentToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface StudentTokenRepository extends JpaRepository<StudentToken, Long> {
    Optional<StudentToken> findByTokenString(String token);

    @Query("SELECT st FROM StudentToken st WHERE st.student.id = :studentId AND (st.isExpired = false OR st.isRevoked = false)")
    List<StudentToken> findAllValidTokensByStudent(Long studentId);
}