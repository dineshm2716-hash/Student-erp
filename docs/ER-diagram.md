# ER diagram

Paste into any Mermaid viewer (GitHub renders it automatically).

```mermaid
erDiagram
  users ||--o{ user_roles : has
  roles ||--o{ user_roles : grants
  users ||--o| students : "login for"
  users ||--o| teachers : "login for"
  users ||--o| parents : "login for"
  parents }o--o{ students : "parent_student"
  academic_years ||--o{ classes : contains
  classes ||--o{ sections : has
  classes }o--o{ subjects : "class_subjects"
  teachers ||--o{ sections : "class teacher of"
  sections ||--o{ students : enrols
  students ||--o{ student_attendance : "marked in"
  students ||--o{ student_fees : owes
  fee_categories ||--o{ student_fees : defines
  student_fees ||--o{ fee_payments : "paid by"
  classes ||--o{ examinations : "sits"
  examinations ||--o{ exam_subjects : includes
  subjects ||--o{ exam_subjects : "tested in"
  exam_subjects ||--o{ exam_results : scored
  students ||--o{ exam_results : earns
  sections ||--o{ timetables : schedules
  subjects ||--o{ timetables : taught
  teachers ||--o{ timetables : teaches
  users ||--o{ announcements : posts
  users ||--o{ refresh_tokens : owns
  users ||--o{ password_reset_tokens : requests
```

## Relationships explained
- **users ↔ roles** is many-to-many through `user_roles`. A login is optionally linked 1-to-1 to a `students`, `teachers` or `parents` row (the `user_id` column there).
- **parents ↔ students** is many-to-many through `parent_student` (one parent, several children; siblings share parents).
- **academic_years → classes → sections → students** is the school hierarchy. A section has one class teacher.
- **student_attendance** has a UNIQUE key `(student_id, attendance_date)`, so one student can never be marked twice on a day.
- **student_fees → fee_payments**: a fee can be paid in instalments; `paid_amount` is kept in step inside one transaction.
- **examinations → exam_subjects → exam_results** (UNIQUE `exam_subject_id, student_id`). Totals, percentage and grade are calculated when the report card is built.
- **timetables** UNIQUE `(section_id, day_of_week, period_no)`.
- **refresh_tokens / password_reset_tokens** store only a SHA-256 hash of the token, never the token itself.
- Students and teachers use **soft delete** (`archived = true`), so history is never lost.
- Every table has `id`, `created_at`, `updated_at`.
