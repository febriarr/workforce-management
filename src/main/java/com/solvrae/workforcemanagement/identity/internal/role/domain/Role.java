package com.solvrae.workforcemanagement.identity.internal.role.domain;

import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import com.solvrae.workforcemanagement.common.persistence.BaseEntity;

@Entity
@Table(name = "role")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Role extends BaseEntity {
    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ADMIN = "ADMIN";

    private String code;
    private String name;
    private String description;
    @Column(name = "system_role")
    private boolean systemRole;

    @ManyToMany
    @BatchSize(size = 50)
    @JoinTable(name = "role_permission",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id"))
    private Set<Permission> permissions = new HashSet<>();

    public Role(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public void update(String name, String description, Set<Permission> newPermissions) {
        this.name = name;
        this.description = description;
        permissions.clear();
        permissions.addAll(newPermissions);
    }

    public void grant(Permission permission) {
        permissions.add(permission);
    }
}
