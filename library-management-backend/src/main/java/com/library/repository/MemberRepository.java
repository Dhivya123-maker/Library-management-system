package com.library.repository;

import com.library.entity.Member;
import com.library.entity.MemberStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    @Query("""
            SELECT m FROM Member m
            WHERE (:search IS NULL OR :search = ''
                OR LOWER(m.name)  LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(m.email) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:status IS NULL OR m.status = :status)
            """)
    Page<Member> searchMembers(@Param("search") String search,
                               @Param("status") MemberStatus status,
                               Pageable pageable);

    long countByStatus(MemberStatus status);
}
