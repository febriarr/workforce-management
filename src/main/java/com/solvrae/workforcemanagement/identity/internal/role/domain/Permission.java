package com.solvrae.workforcemanagement.identity.internal.role.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import com.solvrae.workforcemanagement.common.persistence.BaseEntity;

@Entity
@Table(name = "permission")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Permission extends BaseEntity {
    private String code;
    private String description;

    public Permission(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
