import useFetch from '../../hooks/useFetch';
import useChildren from '../../hooks/useChildren';
import ChildPicker from '../../components/ChildPicker';
import { Badge, Empty, ErrorBox, Loading, PageHeader, StatCard } from '../../components/ui';
import { fmtDate } from '../../utils/format';

const tone = { PRESENT: 'ok', ABSENT: 'bad', LATE: 'warn', LEAVE: '' };
export default function MyAttendance() {
  const { children, childId, setChildId, loading: lc } = useChildren();
  const { data: a, loading, error } = useFetch(childId ? `/attendance/student/${childId}` : null);
  if (lc || loading) return <Loading />;
  if (!childId) return <Empty text="No student record is linked to your account" />;
  return (
    <div>
      <PageHeader title="Attendance" sub="Daily record and overall percentage" />
      <ChildPicker kids={children} value={childId} onChange={setChildId} />
      <ErrorBox>{error}</ErrorBox>
      {a && <>
        <div className="stats">
          <StatCard label="Attendance" value={`${a.percentage}%`} tone={a.percentage >= 75 ? 'var(--ok)' : 'var(--bad)'} />
          <StatCard label="Present" value={a.present} tone="var(--ok)" /><StatCard label="Absent" value={a.absent} tone="var(--bad)" />
          <StatCard label="Late" value={a.late} tone="var(--warn)" /><StatCard label="Leave" value={a.leave} />
        </div>
        <div className="table-wrap"><table><thead><tr><th>Date</th><th>Status</th></tr></thead><tbody>
          {a.records.map((r) => <tr key={r.date}><td>{fmtDate(r.date)}</td><td><Badge tone={tone[r.status]}>{r.status}</Badge></td></tr>)}</tbody></table>
          {!a.records.length && <Empty text="No attendance recorded yet" />}</div></>}
    </div>
  );
}
