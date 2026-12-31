package com.solvrae.workforcemanagement.identity.internal.user.domain;

import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, UUID> {
    /** Mengunci baris supaya login bersamaan untuk akun yang sama diproses bergantian. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.loginId = :loginId")
    Optional<User> findForUpdateByLoginId(@Param("loginId") String loginId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id")
    Optional<User> findForUpdateById(@Param("id") UUID id);

    boolean existsByLoginId(String loginId);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);

    @Query("select count(u) > 0 from User u join u.roles r where r.code = :code")
    boolean existsByRoleCode(@Param("code") String code);

    @Query("select count(u) > 0 from User u join u.roles r where r.id = :roleId")
    boolean existsByRoleId(@Param("roleId") UUID roleId);
}
