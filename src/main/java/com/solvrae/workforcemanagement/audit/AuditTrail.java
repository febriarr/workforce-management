package com.solvrae.workforcemanagement.audit;

import java.util.UUID;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import tools.jackson.databind.json.JsonMapper;
import com.solvrae.workforcemanagement.common.persistence.UuidV7;

/**
 * API publik modul audit. Ikut transaksi pemanggil, jadi perubahan dan catatannya tersimpan bersamaan.
 * Snapshot diubah ke JSON, jadi kirim record view, jangan entity, password, atau hash.
 */
@Component
@RequiredArgsConstructor
public class AuditTrail {
    private final JdbcTemplate jdbc;
    private final JsonMapper json;

    /** @param actorId null untuk kejadian tanpa user, misalnya login dengan akun yang tidak ada */
    @Transactional
    public void record(UUID actorId, String action, String entity, UUID entityId) {
        record(actorId, action, entity, entityId, null, null, null);
    }

    @Transactional
    public void record(UUID actorId, String action, String entity, UUID entityId,
            Object before, Object after, String reason) {
        jdbc.update("insert into audit_log "
                        + "(id, actor_id, action, entity, entity_id, before_data, after_data, reason, ip_address) "
                        + "values (?, ?, ?, ?, ?, cast(? as jsonb), cast(? as jsonb), ?, ?)",
                UuidV7.next(), actorId, action, entity, entityId, toJson(before), toJson(after), reason, clientIp());
    }

    private String toJson(Object value) {
        return value == null ? null : json.writeValueAsString(value);
    }

    private String clientIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            HttpServletRequest request = attributes.getRequest();
            return request.getRemoteAddr();
        }
        return null;
    }
}
