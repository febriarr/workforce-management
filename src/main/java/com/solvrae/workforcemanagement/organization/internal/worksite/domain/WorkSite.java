package com.solvrae.workforcemanagement.organization.internal.worksite.domain;

import java.math.BigDecimal;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import com.solvrae.workforcemanagement.common.persistence.BaseEntity;

@Entity
@Table(name = "work_site")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkSite extends BaseEntity {
    @Column(name = "client_company_id")
    private UUID clientCompanyId;
    private String name;
    private BigDecimal latitude;
    private BigDecimal longitude;
    @Column(name = "radius_m")
    private int radiusM;
    private String timezone;
    @Column(name = "is_active")
    private boolean active = true;

    public WorkSite(UUID clientCompanyId, String name, BigDecimal latitude, BigDecimal longitude, int radiusM,
            String timezone) {
        this.clientCompanyId = clientCompanyId;
        update(name, latitude, longitude, radiusM, timezone, true);
    }

    public void update(String name, BigDecimal latitude, BigDecimal longitude, int radiusM, String timezone,
            boolean active) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.radiusM = radiusM;
        this.timezone = timezone;
        this.active = active;
    }
}
