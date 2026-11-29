package com.schoolerp;

import com.schoolerp.dto.Dtos.StudentRequest;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import com.schoolerp.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository repo;
    @Mock SectionRepository sections;
    @Mock ParentRepository parents;
    @Mock AccessService access;
    @InjectMocks StudentService service;

    @Test void rejectsDuplicateAdmissionNumber() {
        when(repo.existsByAdmissionNo("ADM-1")).thenReturn(true);
        var req = new StudentRequest("ADM-1", "A", "B", LocalDate.of(2012, 1, 1), "M", 1L, null, null, null, null, null, null, null);
        ApiException e = assertThrows(ApiException.class, () -> service.create(req));
        assertEquals(409, e.getStatus().value());
        verify(repo, never()).save(any());
    }
}
