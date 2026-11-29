package com.schoolerp.service;

import com.schoolerp.dto.Dtos.*;
import com.schoolerp.entity.*;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository repo;
    private final SectionRepository sections;
    private final ParentRepository parents;
    private final AccessService access;

    StudentDto dto(Student s) {
        Section sec = s.getSection();
        List<ParentGuardian> ps = parents.byStudent(s.getId());
        ParentGuardian p = ps.isEmpty() ? null : ps.get(0);
        return new StudentDto(s.getId(), s.getAdmissionNo(), s.getFirstName(), s.getLastName(), s.getDob(), s.getGender(),
                sec.getId(), sec.getName(), sec.getSchoolClass().getId(), sec.getSchoolClass().getName(), s.getContact(), s.getAddress(),
                s.getAdmissionDate(), s.getPhotoUrl(), p == null ? null : p.getFullName(), p == null ? null : p.getPhone(), p == null ? null : p.getEmail());
    }

    @Transactional(readOnly = true)
    public Page<StudentDto> list(String q, long classId, long sectionId, Pageable page, User u) {
        boolean all = access.isAdmin(u);
        var ids = all ? List.of(-1L) : List.copyOf(access.teacherSectionIds(u));   // teachers only see their own sections
        return repo.search(q.trim(), classId, sectionId, all, ids.isEmpty() ? List.of(-1L) : ids, page).map(this::dto);
    }

    @Transactional(readOnly = true)
    public StudentDto get(Long id, User u) {
        Student s = repo.findById(id).orElseThrow(() -> ApiException.notFound("Student not found"));
        access.assertCanViewStudent(u, s);
        return dto(s);
    }

    @Transactional
    public StudentDto create(StudentRequest r) {
        if (repo.existsByAdmissionNo(r.admissionNo().trim())) throw ApiException.conflict("Admission number already exists");
        return save(new Student(), r);
    }

    @Transactional
    public StudentDto update(Long id, StudentRequest r) {
        Student s = repo.findById(id).orElseThrow(() -> ApiException.notFound("Student not found"));
        if (!s.getAdmissionNo().equalsIgnoreCase(r.admissionNo().trim()) && repo.existsByAdmissionNo(r.admissionNo().trim()))
            throw ApiException.conflict("Admission number already exists");
        return save(s, r);
    }

    /** Soft delete: the row stays for attendance / fee / exam history. */
    @Transactional
    public void archive(Long id) {
        repo.findById(id).orElseThrow(() -> ApiException.notFound("Student not found")).setArchived(true);
    }

    private StudentDto save(Student s, StudentRequest r) {
        s.setAdmissionNo(r.admissionNo().trim());
        s.setFirstName(r.firstName().trim());
        s.setLastName(r.lastName().trim());
        s.setDob(r.dob());
        s.setGender(r.gender());
        s.setSection(sections.findById(r.sectionId()).orElseThrow(() -> ApiException.badRequest("Section not found")));
        s.setContact(r.contact());
        s.setAddress(r.address());
        s.setAdmissionDate(r.admissionDate());
        s.setPhotoUrl(r.photoUrl());
        repo.save(s);
        linkParent(s, r);
        return dto(s);
    }

    private void linkParent(Student s, StudentRequest r) {
        boolean hasName = r.parentName() != null && !r.parentName().isBlank();
        boolean hasEmail = r.parentEmail() != null && !r.parentEmail().isBlank();
        if (!hasName && !hasEmail) return;
        ParentGuardian p = hasEmail
                ? parents.findByEmail(r.parentEmail().trim().toLowerCase()).orElseGet(ParentGuardian::new)
                : parents.byStudent(s.getId()).stream().findFirst().orElseGet(ParentGuardian::new);
        p.setFullName(hasName ? r.parentName().trim() : (p.getFullName() != null ? p.getFullName() : "Parent of " + s.getFirstName()));
        p.setPhone(r.parentPhone());
        if (hasEmail) p.setEmail(r.parentEmail().trim().toLowerCase());
        p.getStudents().add(s);
        parents.save(p);
    }
}
