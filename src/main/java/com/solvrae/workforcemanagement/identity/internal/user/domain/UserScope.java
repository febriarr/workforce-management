package com.solvrae.workforcemanagement.identity.internal.user.domain;

import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import com.solvrae.workforcemanagement.common.persistence.BaseEntity;

/** Data yang boleh dilihat user: tepat satu department atau satu division per baris. */
@Entity
@Table(name = "user_scope")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserScope extends BaseEntity {
    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "department_id")
    private UUID departmentId;
    @Column(name = "division_id")
    private UUID divisionId;

    private UserScope(UUID userId, UUID departmentId, UUID divisionId) {
        this.userId = userId;
        this.departmentId = departmentId;
        this.divisionId = divisionId;
    }

    public static UserScope department(UUID userId, UUID departmentId) {
        return new UserScope(userId, departmentId, null);
    }

    public static UserScope division(UUID userId, UUID divisionId) {
        return new UserScope(userId, null, divisionId);
    }
}
