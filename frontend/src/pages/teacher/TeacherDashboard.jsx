import { CalendarDays, GraduationCap, School } from 'lucide-react';
import { Link } from 'react-router-dom';
import useFetch from '../../hooks/useFetch';
import { Empty, ErrorBox, Loading, PageHeader, StatCard } from '../../components/ui';
import { fmtDate } from '../../utils/format';

export default function TeacherDashboard() {
  const { data: d, loading, error } = useFetch('/dashboard/teacher');
  if (loading) return <Loading />;
  if (error) return <ErrorBox>{error}</ErrorBox>;
  const total = d.sections.reduce((n, s) => n + s.students, 0);
  return (
    <div>
      <PageHeader title="Your classroom" sub="Classes, schedule and notices for today"><Link className="btn" to="/attendance">Take attendance</Link></PageHeader>
      <div className="stats">
        <StatCard icon={School} label="My sections" value={d.sections.length} />
        <StatCard icon={GraduationCap} label="My students" value={total} tone="var(--accent)" />
        <StatCard icon={CalendarDays} label="Periods today" value={d.todaySchedule.length} tone="var(--ok)" />
      </div>
      <div className="grid g2">
        <div className="card"><h3>Today's schedule</h3>
          {d.todaySchedule.length ? d.todaySchedule.map((t) => <div className="list-item" key={t.id}><b>P{t.periodNo} · {t.subjectName}</b><small>{t.sectionName} · {t.startTime?.slice(0, 5)}–{t.endTime?.slice(0, 5)}</small></div>) : <Empty text="No classes today" />}</div>
        <div className="card"><h3>My sections</h3>
          {d.sections.map((s) => <div className="list-item" key={s.id}><b>{s.label}</b><small>{s.students} students</small></div>)}</div>
        <div className="card"><h3>Upcoming exams</h3>
          {d.upcomingExams.length ? d.upcomingExams.map((e) => <div className="list-item" key={e.id}><b>{e.name}</b><small>{e.className} · {fmtDate(e.startDate)}</small></div>) : <small>None scheduled.</small>}</div>
        <div className="card"><h3>Announcements</h3>
          {d.announcements.map((a) => <div className="list-item" key={a.id}><b>{a.title}</b><small>{a.body}</small></div>)}</div>
      </div>
    </div>
  );
}
