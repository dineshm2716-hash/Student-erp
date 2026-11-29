package com.schoolerp;

import com.schoolerp.entity.*;
import com.schoolerp.repository.*;
import com.schoolerp.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Set;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Boots the whole app on an in-memory H2 database and checks authentication + role authorization end-to-end. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired RoleRepository roles;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwt;
    String adminToken, studentToken;

    private User make(String username, RoleName rn) {
        Role role = roles.findByName(rn).orElseGet(() -> { Role r = new Role(); r.setName(rn); return roles.save(r); });
        return users.findByUsernameOrEmail(username, username).orElseGet(() -> {
            User u = new User();
            u.setFullName(username); u.setUsername(username); u.setEmail(username + "@t.test");
            u.setPasswordHash(encoder.encode("Passw0rd!")); u.setRoles(Set.of(role));
            return users.save(u);
        });
    }

    @BeforeEach void setUp() {
        adminToken = jwt.generate(make("it_admin", RoleName.ADMIN));
        studentToken = jwt.generate(make("it_student", RoleName.STUDENT));
    }

    @Test void anonymousIsRejected() throws Exception { mvc.perform(get("/api/students")).andExpect(status().isUnauthorized()); }
    @Test void garbageTokenIsRejected() throws Exception { mvc.perform(get("/api/students").header("Authorization", "Bearer abc.def.ghi")).andExpect(status().isUnauthorized()); }
    @Test void studentCannotListStudents() throws Exception { mvc.perform(get("/api/students").header("Authorization", "Bearer " + studentToken)).andExpect(status().isForbidden()); }
    @Test void studentCannotOpenAdminDashboard() throws Exception { mvc.perform(get("/api/dashboard/admin").header("Authorization", "Bearer " + studentToken)).andExpect(status().isForbidden()); }
    @Test void adminCanListStudents() throws Exception { mvc.perform(get("/api/students").header("Authorization", "Bearer " + adminToken)).andExpect(status().isOk()); }
    @Test void adminCannotCreateAnotherAdmin() throws Exception {
        mvc.perform(post("/api/users").header("Authorization", "Bearer " + adminToken).contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"X\",\"email\":\"x@t.test\",\"username\":\"xx1\",\"password\":\"Passw0rd!\",\"role\":\"ADMIN\"}")).andExpect(status().isForbidden());
    }
    @Test void loginValidatesInput() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"identifier\":\"\",\"password\":\"\"}")).andExpect(status().isBadRequest());
    }
    @Test void wrongPasswordIs401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"identifier\":\"it_admin\",\"password\":\"nope\"}")).andExpect(status().isUnauthorized());
    }
    @Test void loginSetsHttpOnlyRefreshCookie() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"identifier\":\"it_admin\",\"password\":\"Passw0rd!\"}"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header().string("Set-Cookie", org.hamcrest.Matchers.containsString("HttpOnly")));
    }
}
