import { CalendarCheck, CalendarDays, Wallet } from 'lucide-react';
import useFetch from '../../hooks/useFetch';
import { Empty, ErrorBox, Loading, PageHeader, StatCard } from '../../components/ui';
import { fmtDate, money } from '../../utils/format';

export default function StudentDashboard() {
  const { data: d, loading, error } = useFetch('/dashboard/student');
  if (loading) return <Loading />;
  if (error) return <ErrorBox>{error}</ErrorBox>;
  const s = d.summary;
  return (
    <div>
      <PageHeader title={`Hello, ${s.name.split(' ')[0]}`} sub={s.sectionName} />
      <div className="stats">
        <StatCard icon={CalendarCheck} label="Attendance" value={`${s.attendancePct}%`} tone={s.attendancePct >= 75 ? 'var(--ok)' : 'var(--bad)'} hint={s.attendancePct >= 75 ? 'Great — keep it up' : 'Below 75%'} />
        <StatCard icon={Wallet} label="Fee balance" value={money(s.feeBalance)} tone={s.feeBalance > 0 ? 'var(--bad)' : 'var(--ok)'} />
        <StatCard icon={CalendarDays} label="Periods today" value={d.todaySchedule.length} />
      </div>
      <div className="grid g2">
        <div className="card"><h3>Today's classes</h3>
          {d.todaySchedule.length ? d.todaySchedule.map((t) => <div className="list-item" key={t.id}><b>P{t.periodNo} · {t.subjectName}</b><small>{t.teacherName} · {t.startTime?.slice(0, 5)}–{t.endTime?.slice(0, 5)}</small></div>) : <Empty text="No classes today" />}</div>
        <div className="card"><h3>Upcoming exams</h3>
          {d.upcomingExams.length ? d.upcomingExams.map((e) => <div className="list-item" key={e.id}><b>{e.name}</b><small>{fmtDate(e.startDate)}</small></div>) : <small>None scheduled.</small>}</div>
        <div className="card" style={{ gridColumn: '1/-1' }}><h3>Announcements</h3>
          {d.announcements.map((a) => <div className="list-item" key={a.id}><b>{a.title}</b><small>{a.body}</small></div>)}</div>
      </div>
    </div>
  );
}
