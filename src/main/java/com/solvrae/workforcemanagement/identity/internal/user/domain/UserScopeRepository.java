package com.solvrae.workforcemanagement.identity.internal.user.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserScopeRepository extends JpaRepository<UserScope, UUID> {
    List<UserScope> findByUserId(UUID userId);

    /** Query langsung supaya delete dijalankan sebelum insert pengganti di transaksi yang sama. */
    @Modifying
    @Query("delete from UserScope s where s.userId = :userId")
    void removeAllOfUser(@Param("userId") UUID userId);
}
