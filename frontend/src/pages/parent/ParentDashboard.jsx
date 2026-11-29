import { Link } from 'react-router-dom';
import useFetch from '../../hooks/useFetch';
import { Empty, ErrorBox, Loading, PageHeader } from '../../components/ui';
import { initials, money } from '../../utils/format';

export default function ParentDashboard() {
  const { data: d, loading, error } = useFetch('/dashboard/parent');
  if (loading) return <Loading />;
  if (error) return <ErrorBox>{error}</ErrorBox>;
  return (
    <div>
      <PageHeader title="Your children" sub="A quick look at how everyone is doing" />
      {!d.children.length && <Empty text="No children are linked to your account yet. Please contact the school office." />}
      <div className="grid g2" style={{ marginBottom: 18 }}>
        {d.children.map((c) => (
          <div className="card" key={c.studentId}>
            <div className="cell-user" style={{ marginBottom: 14 }}><div className="avatar">{initials(c.name)}</div><div><b>{c.name}</b><small>{c.sectionName}</small></div></div>
            <small>Attendance — {c.attendancePct}%</small>
            <div className="bar" style={{ margin: '6px 0 14px' }}><i style={{ width: `${c.attendancePct}%`, background: c.attendancePct >= 75 ? 'var(--ok)' : 'var(--bad)' }} /></div>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}><small>Fee balance</small><b>{money(c.feeBalance)}</b></div>
            <div style={{ marginTop: 14, display: 'flex', gap: 8 }}>
              <Link className="btn ghost sm" to="/attendance">Attendance</Link><Link className="btn ghost sm" to="/fees">Fees</Link><Link className="btn ghost sm" to="/exams">Results</Link>
            </div>
          </div>))}
      </div>
      <div className="card"><h3>School announcements</h3>{d.announcements.map((a) => <div className="list-item" key={a.id}><b>{a.title}</b><small>{a.body}</small></div>)}</div>
    </div>
  );
}
