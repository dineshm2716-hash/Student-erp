package com.schoolerp.service;

import com.schoolerp.dto.Dtos.*;
import com.schoolerp.entity.*;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final ParentRepository parents;
    private final AccessService access;

    private UserDto dto(User u) {
        String role = u.getRoles().stream().map(r -> r.getName().name()).sorted().findFirst().orElse("");
        return new UserDto(u.getId(), u.getFullName(), u.getEmail(), u.getUsername(), role, u.isEnabled());
    }

    @Transactional(readOnly = true)
    public Page<UserDto> list(Pageable p) { return users.findAll(p).map(this::dto); }

    @Transactional
    public UserDto create(UserRequest r, User actor) {
        RoleName rn;
        try { rn = RoleName.valueOf(r.role()); } catch (IllegalArgumentException e) { throw ApiException.badRequest("Unknown role"); }
        // privilege rules: nobody creates a SUPER_ADMIN here; only a SUPER_ADMIN creates ADMINs
        if (rn == RoleName.SUPER_ADMIN) throw ApiException.forbidden("Super admin accounts cannot be created through the API");
        if (rn == RoleName.ADMIN && !access.has(actor, RoleName.SUPER_ADMIN)) throw ApiException.forbidden("Only a super admin can create administrators");
        String email = r.email().trim().toLowerCase(), username = r.username().trim().toLowerCase();
        if (users.existsByEmail(email) || users.existsByUsername(username)) throw ApiException.conflict("Email or username already in use");

        User u = new User();
        u.setFullName(r.fullName().trim());
        u.setEmail(email);
        u.setUsername(username);
        u.setPasswordHash(encoder.encode(r.password()));
        u.setRoles(Set.of(roles.findByName(rn).orElseThrow(() -> ApiException.badRequest("Role not initialised"))));
        users.save(u);

        if (r.linkedId() != null) {   // link the account to a student / teacher / parent record
            switch (rn) {
                case STUDENT -> students.findById(r.linkedId()).orElseThrow(() -> ApiException.notFound("Student not found")).setUser(u);
                case TEACHER -> teachers.findById(r.linkedId()).orElseThrow(() -> ApiException.notFound("Teacher not found")).setUser(u);
                case PARENT -> parents.findById(r.linkedId()).orElseThrow(() -> ApiException.notFound("Parent not found")).setUser(u);
                default -> { }
            }
        }
        return dto(u);
    }

    @Transactional
    public UserDto setEnabled(Long id, boolean enabled, User actor) {
        User target = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        if (target.getId().equals(actor.getId())) throw ApiException.badRequest("You cannot change your own status");
        boolean targetIsPrivileged = access.has(target, RoleName.ADMIN) || access.has(target, RoleName.SUPER_ADMIN);
        if (targetIsPrivileged && !access.has(actor, RoleName.SUPER_ADMIN)) throw ApiException.forbidden("Only a super admin can change administrator accounts");
        target.setEnabled(enabled);
        return dto(target);
    }
}
