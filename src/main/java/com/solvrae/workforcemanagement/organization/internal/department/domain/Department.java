package com.solvrae.workforcemanagement.organization.internal.department.domain;

import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import com.solvrae.workforcemanagement.common.persistence.BaseEntity;

@Entity
@Table(name = "department")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Department extends BaseEntity {
    @Column(name = "client_company_id")
    private UUID clientCompanyId;
    private String name;
    @Column(name = "is_active")
    private boolean active = true;

    public Department(UUID clientCompanyId, String name) {
        this.clientCompanyId = clientCompanyId;
        this.name = name;
    }

    public void update(String name, boolean active) {
        this.name = name;
        this.active = active;
    }
}
