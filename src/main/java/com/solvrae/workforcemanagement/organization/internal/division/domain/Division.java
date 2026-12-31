package com.solvrae.workforcemanagement.organization.internal.division.domain;

import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import com.solvrae.workforcemanagement.common.persistence.BaseEntity;

/** Kolom attendance_policy_id dipetakan nanti oleh fitur kebijakan absensi. */
@Entity
@Table(name = "division")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Division extends BaseEntity {
    @Column(name = "department_id")
    private UUID departmentId;
    private String name;
    @Column(name = "is_active")
    private boolean active = true;

    public Division(UUID departmentId, String name) {
        this.departmentId = departmentId;
        this.name = name;
    }

    public void update(String name, boolean active) {
        this.name = name;
        this.active = active;
    }
}
