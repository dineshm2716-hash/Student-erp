package com.schoolerp.dto;

import com.schoolerp.entity.Announcement;
import com.schoolerp.entity.Attendance;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** All request/response objects live here as Java records, so entities are never exposed. */
public final class Dtos {
    private Dtos() {}
    public static final String STRONG = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^\\w\\s]).{8,64}$";
    public static final String STRONG_MSG = "Password must be 8+ characters with upper, lower, number and symbol";

    // ---- auth ----
    public record LoginRequest(@NotBlank(message = "Username or email is required") String identifier,
                               @NotBlank(message = "Password is required") String password) {}
    public record UserInfo(Long id, String fullName, String email, String username, List<String> roles,
                           Long studentId, Long teacherId, Long parentId, Long sectionId) {}
    public record AuthResponse(String accessToken, UserInfo user) {}
    public record ForgotRequest(@NotBlank @Email String email) {}
    public record ResetRequest(@NotBlank String token, @NotBlank @Pattern(regexp = STRONG, message = STRONG_MSG) String newPassword) {}
    public record ChangePasswordRequest(@NotBlank String currentPassword, @NotBlank @Pattern(regexp = STRONG, message = STRONG_MSG) String newPassword) {}

    // ---- users ----
    public record UserRequest(@NotBlank String fullName, @NotBlank @Email String email, @NotBlank @Size(min = 3, max = 60) String username,
                              @NotBlank @Pattern(regexp = STRONG, message = STRONG_MSG) String password,
                              @NotBlank String role, Long linkedId) {}
    public record UserDto(Long id, String fullName, String email, String username, String role, boolean enabled) {}
    public record StatusRequest(boolean enabled) {}

    // ---- students / teachers / parents ----
    public record StudentRequest(@NotBlank String admissionNo, @NotBlank String firstName, @NotBlank String lastName,
                                 @NotNull LocalDate dob, @NotBlank String gender, @NotNull Long sectionId, String contact, String address,
                                 LocalDate admissionDate, String photoUrl, String parentName, String parentPhone, @Email String parentEmail) {}
    public record StudentDto(Long id, String admissionNo, String firstName, String lastName, LocalDate dob, String gender,
                             Long sectionId, String sectionName, Long classId, String className, String contact, String address,
                             LocalDate admissionDate, String photoUrl, String parentName, String parentPhone, String parentEmail) {}
    public record TeacherRequest(@NotBlank String employeeId, @NotBlank String fullName, @Email String email, String phone,
                                 String qualification, String subject, @PositiveOrZero Integer experienceYears) {}
    public record TeacherDto(Long id, String employeeId, String fullName, String email, String phone, String qualification,
                             String subject, Integer experienceYears, String assigned) {}
    public record ParentDto(Long id, String fullName, String phone, String email) {}

    // ---- academics ----
    public record YearRequest(@NotBlank String name, @NotNull LocalDate startDate, @NotNull LocalDate endDate, boolean currentYear) {}
    public record YearDto(Long id, String name, LocalDate startDate, LocalDate endDate, boolean currentYear) {}
    public record SubjectRequest(@NotBlank String name, @NotBlank String code) {}
    public record SubjectDto(Long id, String name, String code) {}
    public record ClassRequest(@NotBlank String name, Long academicYearId, List<Long> subjectIds) {}
    public record ClassDto(Long id, String name, Long academicYearId, String academicYearName, List<Long> subjectIds, String subjects) {}
    public record SectionRequest(@NotBlank String name, @NotNull Long classId, Long classTeacherId) {}
    public record SectionDto(Long id, String name, Long classId, String className, Long classTeacherId, String classTeacherName, String label) {}

    // ---- attendance ----
    public record AttendanceEntry(@NotNull Long studentId, @NotNull Attendance.Status status) {}
    public record AttendanceRequest(@NotNull Long sectionId, @NotNull LocalDate date, @NotEmpty List<@Valid AttendanceEntry> entries) {}
    public record AttendanceRow(Long studentId, String name, String admissionNo, Attendance.Status status) {}
    public record AttendanceRecord(LocalDate date, Attendance.Status status) {}
    public record AttendanceSummary(long present, long absent, long late, long leave, long total, double percentage, List<AttendanceRecord> records) {}
    public record AttendanceReportRow(Long studentId, String name, long present, long absent, long late, long leave, double percentage) {}

    // ---- fees ----
    public record FeeCategoryRequest(@NotBlank String name, String description, @NotNull @PositiveOrZero BigDecimal defaultAmount) {}
    public record FeeCategoryDto(Long id, String name, String description, BigDecimal defaultAmount) {}
    public record FeeAssignRequest(Long studentId, Long sectionId, @NotNull Long categoryId, @Positive BigDecimal amount, @NotNull LocalDate dueDate) {}
    public record PaymentRequest(@NotNull Long studentFeeId, @NotNull @Positive BigDecimal amount, @NotBlank String method) {}
    public record PaymentDto(Long id, String receiptNo, BigDecimal amount, LocalDate paidOn, String method) {}
    public record FeeDto(Long id, Long studentId, String studentName, String admissionNo, String category, BigDecimal amount,
                         BigDecimal paid, BigDecimal balance, LocalDate dueDate, String status, List<PaymentDto> payments) {}
    public record ReceiptDto(Long paymentId, String receiptNo, String studentName, String admissionNo, String sectionName, String category,
                             BigDecimal amount, LocalDate paidOn, String method, BigDecimal balanceAfter, String receivedBy) {}

    // ---- exams ----
    public record ExamSubjectInput(@NotNull Long subjectId, @NotNull @Positive BigDecimal maxMarks, @NotNull @PositiveOrZero BigDecimal passMarks, LocalDate examDate) {}
    public record ExamRequest(@NotBlank String name, @NotNull Long classId, @NotNull LocalDate startDate, @NotNull LocalDate endDate,
                              @NotEmpty List<@Valid ExamSubjectInput> subjects) {}
    public record ExamSubjectDto(Long id, Long subjectId, String subjectName, BigDecimal maxMarks, BigDecimal passMarks, LocalDate examDate) {}
    public record ExamDto(Long id, String name, Long classId, String className, LocalDate startDate, LocalDate endDate, boolean published, List<ExamSubjectDto> subjects) {}
    public record MarkEntry(@NotNull Long studentId, BigDecimal marks) {}
    public record MarksRequest(@NotNull Long examSubjectId, @NotEmpty List<@Valid MarkEntry> entries) {}
    public record MarkRow(Long studentId, String name, String admissionNo, BigDecimal marks) {}
    public record SubjectResult(String subject, BigDecimal marks, BigDecimal max, String grade) {}
    public record ExamResultDto(Long examId, String examName, List<SubjectResult> subjects, BigDecimal total, BigDecimal max, double percentage, String grade, boolean passed) {}
    public record ReportCard(String studentName, String admissionNo, String sectionName, List<ExamResultDto> exams) {}

    // ---- timetable / announcements ----
    public record TimetableRequest(@NotNull Long sectionId, @Min(1) @Max(7) int dayOfWeek, @Min(1) @Max(12) int periodNo, @NotNull LocalTime startTime,
                                   @NotNull LocalTime endTime, @NotNull Long subjectId, @NotNull Long teacherId) {}
    public record TimetableDto(Long id, Long sectionId, String sectionName, int dayOfWeek, int periodNo, LocalTime startTime, LocalTime endTime, String subjectName, String teacherName) {}
    public record AnnouncementRequest(@NotBlank String title, @NotBlank String body, @NotNull Announcement.Audience audience, LocalDate eventDate, boolean published) {}
    public record AnnouncementDto(Long id, String title, String body, Announcement.Audience audience, LocalDate eventDate, boolean published, String createdBy, java.time.LocalDateTime createdAt) {}
}
