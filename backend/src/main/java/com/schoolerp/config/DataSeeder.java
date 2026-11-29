package com.schoolerp.config;

import com.schoolerp.entity.*;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/**
 * Runs at start-up. Always makes sure the 5 roles exist. On an EMPTY database it also creates demo data
 * (set app.seed.enabled=false to skip). Demo logins: superadmin, admin, teacher, student, parent  (password = SEED_PASSWORD).
 */
@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {
    private final RoleRepository roles;
    private final UserRepository users;
    private final AcademicYearRepository years;
    private final SubjectRepository subjects;
    private final SchoolClassRepository classes;
    private final SectionRepository sections;
    private final TeacherRepository teachers;
    private final StudentRepository students;
    private final ParentRepository parents;
    private final FeeCategoryRepository categories;
    private final StudentFeeRepository fees;
    private final FeePaymentRepository payments;
    private final AttendanceRepository attendance;
    private final ExamRepository exams;
    private final ExamSubjectRepository examSubjects;
    private final ExamResultRepository results;
    private final TimetableRepository timetables;
    private final AnnouncementRepository announcements;
    private final PasswordEncoder encoder;
    @Value("${app.seed.enabled:true}") private boolean enabled;
    @Value("${app.seed.password}") private String password;

    private User user(String name, String username, RoleName role) {
        User u = new User();
        u.setFullName(name); u.setUsername(username); u.setEmail(username + "@chalkline.school");
        u.setPasswordHash(encoder.encode(password));
        u.setRoles(Set.of(roles.findByName(role).orElseThrow()));
        return users.save(u);
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (RoleName r : RoleName.values())
            if (roles.findByName(r).isEmpty()) { Role x = new Role(); x.setName(r); roles.save(x); }
        if (!enabled || users.count() > 0) return;

        user("Sam Rao (Super Admin)", "superadmin", RoleName.SUPER_ADMIN);
        user("Priya Nair (Admin)", "admin", RoleName.ADMIN);
        User tu = user("Anita Sharma", "teacher", RoleName.TEACHER);
        User su = user("Aarav Mehta", "student", RoleName.STUDENT);
        User pu = user("Rajesh Mehta", "parent", RoleName.PARENT);

        AcademicYear y = new AcademicYear();
        y.setName("2026-2027"); y.setStartDate(LocalDate.of(2026, 6, 1)); y.setEndDate(LocalDate.of(2027, 4, 30)); y.setCurrentYear(true);
        years.save(y);
        List<Subject> subs = new ArrayList<>();
        for (String[] s : new String[][]{{"Mathematics", "MATH"}, {"English", "ENG"}, {"Science", "SCI"}, {"Social Studies", "SOC"}}) {
            Subject sub = new Subject(); sub.setName(s[0]); sub.setCode(s[1]); subs.add(subjects.save(sub));
        }
        SchoolClass c = new SchoolClass();
        c.setName("Grade 8"); c.setAcademicYear(y); c.setSubjects(new HashSet<>(subs));
        classes.save(c);

        Teacher t = new Teacher();
        t.setEmployeeId("EMP-001"); t.setFullName("Anita Sharma"); t.setEmail("teacher@chalkline.school"); t.setPhone("9876500001");
        t.setQualification("M.Sc, B.Ed"); t.setSubject("Mathematics"); t.setExperienceYears(9); t.setUser(tu);
        teachers.save(t);
        Teacher t2 = new Teacher();
        t2.setEmployeeId("EMP-002"); t2.setFullName("Karthik Raman"); t2.setEmail("karthik@chalkline.school"); t2.setQualification("M.A, B.Ed");
        t2.setSubject("English"); t2.setExperienceYears(5);
        teachers.save(t2);

        Section a = new Section(); a.setName("A"); a.setSchoolClass(c); a.setClassTeacher(t); sections.save(a);
        Section b = new Section(); b.setName("B"); b.setSchoolClass(c); b.setClassTeacher(t2); sections.save(b);

        String[][] kids = {{"ADM-0001", "Aarav", "Mehta", "M"}, {"ADM-0002", "Diya", "Mehta", "F"}, {"ADM-0003", "Rohan", "Iyer", "M"},
                {"ADM-0004", "Meera", "Nair", "F"}, {"ADM-0005", "Kabir", "Singh", "M"}, {"ADM-0006", "Ishita", "Rao", "F"}};
        List<Student> list = new ArrayList<>();
        for (int i = 0; i < kids.length; i++) {
            Student s = new Student();
            s.setAdmissionNo(kids[i][0]); s.setFirstName(kids[i][1]); s.setLastName(kids[i][2]); s.setGender(kids[i][3]);
            s.setDob(LocalDate.of(2012, 1 + i, 10 + i)); s.setSection(i < 4 ? a : b); s.setContact("98765000" + (10 + i));
            s.setAddress("Chennai, Tamil Nadu"); s.setAdmissionDate(LocalDate.of(2026, 6, 1));
            if (i == 0) s.setUser(su);
            list.add(students.save(s));
        }
        ParentGuardian p = new ParentGuardian();
        p.setFullName("Rajesh Mehta"); p.setPhone("9876500099"); p.setEmail("parent@chalkline.school"); p.setUser(pu);
        p.getStudents().add(list.get(0)); p.getStudents().add(list.get(1));
        parents.save(p);

        // attendance for the last 7 days
        Random rnd = new Random(42);
        Attendance.Status[] pool = {Attendance.Status.PRESENT, Attendance.Status.PRESENT, Attendance.Status.PRESENT, Attendance.Status.PRESENT,
                Attendance.Status.LATE, Attendance.Status.ABSENT, Attendance.Status.LEAVE};
        for (int d = 0; d < 7; d++) for (Student s : list) {
            Attendance at = new Attendance();
            at.setStudent(s); at.setAttendanceDate(LocalDate.now().minusDays(d)); at.setStatus(pool[rnd.nextInt(pool.length)]); at.setMarkedBy(tu);
            attendance.save(at);
        }

        // fees
        FeeCategory tuition = new FeeCategory(); tuition.setName("Tuition"); tuition.setDescription("Term tuition fee"); tuition.setDefaultAmount(new BigDecimal("25000"));
        FeeCategory bus = new FeeCategory(); bus.setName("Transport"); bus.setDescription("School bus"); bus.setDefaultAmount(new BigDecimal("6000"));
        categories.save(tuition); categories.save(bus);
        for (int i = 0; i < list.size(); i++) {
            StudentFee f = new StudentFee();
            f.setStudent(list.get(i)); f.setCategory(tuition); f.setAmount(tuition.getDefaultAmount()); f.setDueDate(LocalDate.now().plusDays(20 - i * 12));
            if (i < 2) { f.setPaidAmount(new BigDecimal("10000")); }
            fees.save(f);
            if (i < 2) {
                FeePayment fp = new FeePayment();
                fp.setStudentFee(f); fp.setAmount(new BigDecimal("10000")); fp.setPaidOn(LocalDate.now().minusDays(15)); fp.setPayMethod("UPI");
                fp.setReceiptNo("RCP-SEED-" + (i + 1)); payments.save(fp);
            }
        }

        // exams: one published (with results) and one upcoming
        Exam done = new Exam();
        done.setName("Unit Test 1"); done.setSchoolClass(c); done.setStartDate(LocalDate.now().minusDays(30)); done.setEndDate(LocalDate.now().minusDays(26)); done.setPublished(true);
        exams.save(done);
        Exam next = new Exam();
        next.setName("Mid-Term Exam"); next.setSchoolClass(c); next.setStartDate(LocalDate.now().plusDays(14)); next.setEndDate(LocalDate.now().plusDays(20));
        exams.save(next);
        for (Subject sub : subs.subList(0, 3)) {
            ExamSubject es = new ExamSubject(); es.setExam(done); es.setSubject(sub); es.setMaxMarks(new BigDecimal("50")); es.setPassMarks(new BigDecimal("18")); es.setExamDate(done.getStartDate());
            examSubjects.save(es);
            for (Student s : list) { ExamResult r = new ExamResult(); r.setExamSubject(es); r.setStudent(s); r.setMarks(BigDecimal.valueOf(26 + rnd.nextInt(24))); results.save(r); }
            ExamSubject en = new ExamSubject(); en.setExam(next); en.setSubject(sub); en.setMaxMarks(new BigDecimal("100")); en.setPassMarks(new BigDecimal("35")); en.setExamDate(next.getStartDate().plusDays(subs.indexOf(sub)));
            examSubjects.save(en);
        }

        // timetable for 8-A (Mon-Fri, 4 periods)
        LocalTime start = LocalTime.of(9, 0);
        for (int day = 1; day <= 5; day++) for (int per = 1; per <= 4; per++) {
            Timetable tt = new Timetable();
            tt.setSection(a); tt.setDayOfWeek(day); tt.setPeriodNo(per); tt.setStartTime(start.plusMinutes(50L * (per - 1))); tt.setEndTime(start.plusMinutes(50L * per - 5));
            tt.setSubject(subs.get((day + per) % 4)); tt.setTeacher(per % 2 == 0 ? t2 : t);
            timetables.save(tt);
        }

        String[][] news = {{"Welcome back to school!", "ALL", "Classes for the new academic year begin Monday. Please carry your ID cards."},
                {"Parent-Teacher Meeting", "PARENTS", "PTM for Grade 8 will be held on the first Saturday of next month, 10 AM onward."},
                {"Staff meeting", "TEACHERS", "All teachers: curriculum planning meeting in the staff room at 3:30 PM on Friday."},
                {"Inter-house quiz", "STUDENTS", "Register with your class teacher for the inter-house quiz. Last date: this Friday."}};
        for (String[] n : news) {
            Announcement an = new Announcement();
            an.setTitle(n[0]); an.setAudience(Announcement.Audience.valueOf(n[1])); an.setBody(n[2]); an.setEventDate(LocalDate.now().plusDays(10));
            announcements.save(an);
        }
        log.info("Demo data created. Log in as superadmin / admin / teacher / student / parent");
    }
}
