package com.solvrae.workforcemanagement;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Test alur lengkap dengan server dan PostgreSQL asli. Membutuhkan Docker. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "app.security.cookie-secure=false",
        "app.security.login-requests-per-minute=1000",
        "app.security.ip-requests-per-minute=10000",
        "app.bootstrap.password=Bootstrap-Passw0rd"})
@Import(AuthFlowTests.Containers.class)
class AuthFlowTests {

    @TestConfiguration(proxyBeanMethods = false)
    static class Containers {
        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:17");
        }
    }

    private static final String INITIAL = "Bootstrap-Passw0rd";
    private static final String CHANGED = "Changed-Passw0rd1";

    @LocalServerPort
    int port;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    JsonMapper json;
    @Autowired
    org.springframework.security.crypto.password.PasswordEncoder encoder;

    @BeforeEach
    void reset() {
        for (String table : new String[] {"spring_session", "audit_log", "user_device", "user_scope"}) {
            jdbc.update("delete from " + table);
        }
        jdbc.update("delete from app_user where login_id <> 'superadmin'");
        for (String table : new String[] {"employee", "division", "department", "client_company"}) {
            jdbc.update("delete from " + table);
        }
        jdbc.update("update app_user set password_hash = ?, must_change_password = true, failed_login_attempts = 0, "
                + "locked_until = null, active_session_id = null, active_device_hash = null", encoder.encode(INITIAL));
    }

    private HttpResponse<String> send(HttpClient client, String method, String path, String body, String... headers)
            throws IOException, InterruptedException {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body));
        if (headers.length > 0) {
            builder.headers(headers);
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String credentials(String password, String device) {
        return credentials("superadmin", password, device);
    }

    private String credentials(String loginId, String password, String device) {
        return "{\"loginId\":\"" + loginId + "\",\"password\":\"" + password + "\",\"deviceKey\":\"" + device + "\"}";
    }

    private HttpResponse<String> mobileLogin(String password, String device) throws Exception {
        return send(HttpClient.newHttpClient(), "POST", "/api/v1/auth/login", credentials(password, device),
                "X-Client-Type", "mobile");
    }

    private HttpResponse<String> mobile(String token, String method, String path, String body) throws Exception {
        return send(HttpClient.newHttpClient(), method, path, body,
                "X-Client-Type", "mobile", "X-Auth-Token", token);
    }

    private String token(HttpResponse<String> response) {
        return response.headers().firstValue("X-Auth-Token").orElseThrow();
    }

    private String code(HttpResponse<String> response) {
        JsonNode node = json.readTree(response.body());
        return node.get("code").asString();
    }

    @Test
    void anonymousRequestIsRejected() throws Exception {
        var response = send(HttpClient.newHttpClient(), "GET", "/api/v1/users", null);

        assertEquals(401, response.statusCode());
        assertEquals("UNAUTHENTICATED", code(response));
    }

    @Test
    void webLoginRequiresCsrfToken() throws Exception {
        var client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
        assertEquals(403, send(client, "POST", "/api/v1/auth/login", credentials(INITIAL, "")).statusCode());

        var csrf = json.readTree(send(client, "GET", "/api/v1/auth/csrf", null).body());
        var login = send(client, "POST", "/api/v1/auth/login", credentials(INITIAL, ""),
                csrf.get("headerName").asString(), csrf.get("token").asString());

        assertEquals(200, login.statusCode());
        assertEquals(200, send(client, "GET", "/api/v1/auth/me", null).statusCode());
    }

    @Test
    void secondDeviceIsBlockedWhileSessionIsActive() throws Exception {
        assertEquals(200, mobileLogin(INITIAL, "phone-a").statusCode());

        var second = mobileLogin(INITIAL, "phone-b");

        assertEquals(409, second.statusCode());
        assertEquals("SESSION_ALREADY_ACTIVE", code(second));
    }

    @Test
    void sameDeviceReplacesItsOwnSession() throws Exception {
        String first = token(mobileLogin(INITIAL, "phone-a"));
        String second = token(mobileLogin(INITIAL, "phone-a"));

        assertEquals(401, mobile(first, "GET", "/api/v1/auth/me", null).statusCode());
        assertEquals(200, mobile(second, "GET", "/api/v1/auth/me", null).statusCode());
    }

    @Test
    void logoutReleasesTheSlot() throws Exception {
        String token = token(mobileLogin(INITIAL, "phone-a"));
        assertEquals(204, mobile(token, "POST", "/api/v1/auth/logout", null).statusCode());

        assertEquals(401, mobile(token, "GET", "/api/v1/auth/me", null).statusCode());
        assertEquals(200, mobileLogin(INITIAL, "phone-b").statusCode());
    }

    @Test
    void temporaryPasswordMustBeChangedBeforeUsingTheSystem() throws Exception {
        String token = token(mobileLogin(INITIAL, "phone-a"));
        assertEquals("PASSWORD_CHANGE_REQUIRED", code(mobile(token, "GET", "/api/v1/users", null)));

        var change = mobile(token, "POST", "/api/v1/auth/change-password",
                "{\"currentPassword\":\"" + INITIAL + "\",\"newPassword\":\"" + CHANGED + "\"}");
        assertEquals(204, change.statusCode());

        String renewed = token(mobileLogin(CHANGED, "phone-a"));
        assertEquals(200, mobile(renewed, "GET", "/api/v1/users", null).statusCode());
    }

    @Test
    void accountLocksAfterRepeatedFailures() throws Exception {
        for (int attempt = 0; attempt < 5; attempt++) {
            assertEquals(401, mobileLogin("Wrong-Passw0rd1", "phone-a").statusCode());
        }

        assertEquals(401, mobileLogin(INITIAL, "phone-a").statusCode());
    }

    @Test
    void generatedIdsAreUuidVersion7() {
        UUID superAdmin = jdbc.queryForObject("select id from app_user where login_id = 'superadmin'", UUID.class);

        assertEquals(7, superAdmin.version());
    }

    @Test
    void adminCannotTouchOtherAdminsOrRoles() throws Exception {
        createUser("admin.a", null, "ADMIN");
        UUID other = createUser("admin.b", null, "ADMIN");
        String token = token(login("admin.a", "x"));

        assertEquals(403, mobile(token, "DELETE", "/api/v1/users/" + other + "/session", null).statusCode());
        assertEquals(403, mobile(token, "POST", "/api/v1/roles",
                "{\"code\":\"HACK\",\"name\":\"Hack\",\"permissions\":[]}").statusCode());
    }

    @Test
    void secondEmployeeDeviceWaitsForApproval() throws Exception {
        UUID employee = UUID.randomUUID();
        jdbc.update("insert into employee (id, employee_no, full_name, phone, joined_on) "
                + "values (?, 'E-1', 'Budi', '0800', current_date)", employee);
        UUID user = createUser("budi", employee, null);
        createUser("admin.a", null, "ADMIN");

        String first = token(login("budi", "phone-a"));
        assertEquals(204, mobile(first, "POST", "/api/v1/auth/logout", null).statusCode());
        login("budi", "phone-b");

        assertEquals("ACTIVE", deviceStatus(user, 0));
        assertEquals("PENDING", deviceStatus(user, 1));

        UUID pending = jdbc.queryForObject(
                "select id from user_device where user_id = ? and status = 'PENDING'", UUID.class, user);
        String admin = token(login("admin.a", "x"));
        assertEquals(200, mobile(admin, "POST", "/api/v1/devices/" + pending + "/approve", null).statusCode());

        assertEquals("REVOKED", deviceStatus(user, 0));
        assertEquals("ACTIVE", deviceStatus(user, 1));
    }

    private HttpResponse<String> login(String loginId, String device) throws Exception {
        return send(HttpClient.newHttpClient(), "POST", "/api/v1/auth/login",
                credentials(loginId, CHANGED, device), "X-Client-Type", "mobile");
    }

    private String deviceStatus(UUID user, int index) {
        return jdbc.queryForList("select status from user_device where user_id = ? order by created_at",
                String.class, user).get(index);
    }

    private UUID createUser(String loginId, UUID employeeId, String roleCode) {
        UUID id = UUID.randomUUID();
        jdbc.update("insert into app_user (id, login_id, full_name, password_hash, employee_id, must_change_password) "
                + "values (?, ?, ?, ?, ?, false)", id, loginId, loginId, encoder.encode(CHANGED), employeeId);
        if (roleCode != null) {
            jdbc.update("insert into user_role (user_id, role_id) select ?, id from role where code = ?",
                    id, roleCode);
        }
        return id;
    }

    @Test
    void moduleStructureIsOnlyVisibleWithSystemPermission() throws Exception {
        createUser("admin.a", null, "ADMIN");
        jdbc.update("update app_user set must_change_password = false");

        String admin = token(login("admin.a", "x"));
        String superAdmin = token(mobileLogin(INITIAL, "phone-a"));

        assertEquals(403, mobile(admin, "GET", "/actuator/modulith", null).statusCode());
        assertEquals(200, mobile(superAdmin, "GET", "/actuator/modulith", null).statusCode());
    }

    @Test
    void invalidPayloadDoesNotLeakInternals() throws Exception {
        var response = send(HttpClient.newHttpClient(), "POST", "/api/v1/auth/login", "{broken",
                "X-Client-Type", "mobile");

        assertEquals(400, response.statusCode());
        assertFalse(response.body().contains("Exception"));
    }
}
