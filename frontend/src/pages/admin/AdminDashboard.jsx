import { CalendarCheck, GraduationCap, HeartHandshake, School, Users, Wallet } from 'lucide-react';
import { Bar, BarChart, CartesianGrid, Legend, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import useFetch from '../../hooks/useFetch';
import { ErrorBox, Loading, PageHeader, StatCard } from '../../components/ui';
import { fmtDate, money } from '../../utils/format';

export default function AdminDashboard() {
  const { data: d, loading, error } = useFetch('/dashboard/admin');
  if (loading) return <Loading />;
  if (error) return <ErrorBox>{error}</ErrorBox>;
  const t = d.todayAttendance;
  const marked = t.present + t.absent + t.late + t.leave;
  return (
    <div>
      <PageHeader title="School overview" sub="Live numbers from across the school" />
      <div className="stats">
        <StatCard icon={GraduationCap} label="Students" value={d.students} />
        <StatCard icon={Users} label="Teachers" value={d.teachers} tone="var(--accent)" />
        <StatCard icon={School} label="Classes" value={d.classes} />
        <StatCard icon={HeartHandshake} label="Parents" value={d.parents} tone="var(--accent)" />
        <StatCard icon={CalendarCheck} label="Present today" value={marked ? `${t.present + t.late}/${marked}` : '—'} hint={marked ? `${t.absent} absent · ${t.leave} on leave` : 'Not marked yet'} tone="var(--ok)" />
        <StatCard icon={Wallet} label="Pending fees" value={money(d.pendingFees)} tone="var(--bad)" />
      </div>
      <div className="grid g2">
        <div className="card"><h3>Attendance — last 7 days</h3>
          <ResponsiveContainer width="100%" height={250}>
            <BarChart data={d.attendanceTrend}><CartesianGrid strokeDasharray="3 3" vertical={false} /><XAxis dataKey="day" fontSize={12} /><YAxis allowDecimals={false} fontSize={12} /><Tooltip /><Legend />
              <Bar dataKey="present" name="Present" stackId="a" fill="#17a06b" /><Bar dataKey="absent" name="Absent" stackId="a" fill="#d64545" radius={[4, 4, 0, 0]} /></BarChart>
          </ResponsiveContainer></div>
        <div className="card"><h3>Fee collection — last 6 months</h3>
          <ResponsiveContainer width="100%" height={250}>
            <BarChart data={d.feeCollection}><CartesianGrid strokeDasharray="3 3" vertical={false} /><XAxis dataKey="month" fontSize={12} /><YAxis fontSize={12} /><Tooltip formatter={(v) => money(v)} />
              <Bar dataKey="amount" name="Collected" fill="#0f1f4a" radius={[6, 6, 0, 0]} /></BarChart>
          </ResponsiveContainer></div>
        <div className="card"><h3>Upcoming examinations</h3>
          {d.upcomingExams.length ? d.upcomingExams.map((e) => <div className="list-item" key={e.id}><b>{e.name}</b><small>{e.className} · starts {fmtDate(e.startDate)}</small></div>) : <small>No exams scheduled.</small>}</div>
        <div className="card"><h3>Recent announcements</h3>
          {d.announcements.length ? d.announcements.map((a) => <div className="list-item" key={a.id}><b>{a.title}</b><small>{a.audience} · {fmtDate(a.createdAt)}</small></div>) : <small>Nothing posted yet.</small>}</div>
      </div>
    </div>
  );
}
