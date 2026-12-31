package com.solvrae.workforcemanagement.organization.internal.clientcompany.query;

import java.util.UUID;
import com.solvrae.workforcemanagement.organization.internal.clientcompany.domain.ClientCompany;

public record ClientCompanyView(UUID id, String code, String name, boolean active) {
    public static ClientCompanyView from(ClientCompany c) {
        return new ClientCompanyView(c.getId(), c.getCode(), c.getName(), c.isActive());
    }
}
