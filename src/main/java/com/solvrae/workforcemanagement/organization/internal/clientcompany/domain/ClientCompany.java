package com.solvrae.workforcemanagement.organization.internal.clientcompany.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import com.solvrae.workforcemanagement.common.persistence.BaseEntity;

@Entity
@Table(name = "client_company")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClientCompany extends BaseEntity {
    private String code;
    private String name;
    @Column(name = "is_active")
    private boolean active = true;

    public ClientCompany(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public void update(String name, boolean active) {
        this.name = name;
        this.active = active;
    }
}
