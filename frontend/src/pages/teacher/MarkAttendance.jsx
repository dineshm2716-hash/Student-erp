import { useEffect, useState } from 'react';
import { Save } from 'lucide-react';
import api, { errMsg } from '../../services/api';
import { Empty, ErrorBox, Loading, PageHeader, Tabs, useToast } from '../../components/ui';
import { todayISO, monthISO } from '../../utils/format';

const STATUSES = ['PRESENT', 'ABSENT', 'LATE', 'LEAVE'];

export default function MarkAttendance() {
  const toast = useToast();
  const [tab, setTab] = useState('Mark attendance');
  const [sections, setSections] = useState([]);
  const [sectionId, setSectionId] = useState('');
  const [date, setDate] = useState(todayISO());
  const [month, setMonth] = useState(monthISO());
  const [rows, setRows] = useState([]); const [report, setReport] = useState([]);
  const [loading, setLoading] = useState(false); const [error, setError] = useState(''); const [saving, setSaving] = useState(false);

  useEffect(() => { api.get('/sections').then((r) => { setSections(r.data); setSectionId(r.data[0]?.id ?? ''); }); }, []);
  useEffect(() => {
    if (!sectionId) return;
    setLoading(true); setError('');
    const req = tab === 'Mark attendance'
      ? api.get('/attendance', { params: { sectionId, date } }).then((r) => setRows(r.data.map((x) => ({ ...x, status: x.status || 'PRESENT' }))))
      : api.get(`/attendance/class/${sectionId}`, { params: { month } }).then((r) => setReport(r.data));
    req.catch((e) => setError(errMsg(e))).finally(() => setLoading(false));
  }, [sectionId, date, month, tab]);

  const setAll = (status) => setRows((r) => r.map((x) => ({ ...x, status })));
  const save = async () => {
    setSaving(true);
    try { await api.post('/attendance', { sectionId: Number(sectionId), date, entries: rows.map((r) => ({ studentId: r.studentId, status: r.status })) }); toast('Attendance saved'); }
    catch (e) { toast(errMsg(e), 'error'); } finally { setSaving(false); }
  };
  const counts = STATUSES.map((s) => [s, rows.filter((r) => r.status === s).length]);

  return (
    <div>
      <PageHeader title="Attendance" sub="Daily roll call and monthly summaries" />
      <Tabs tabs={['Mark attendance', 'Monthly report']} value={tab} onChange={setTab} />
      <div className="toolbar">
        <select value={sectionId} onChange={(e) => setSectionId(e.target.value)} aria-label="Section">{sections.map((s) => <option key={s.id} value={s.id}>{s.label}</option>)}</select>
        {tab === 'Mark attendance'
          ? <input className="input" type="date" max={todayISO()} value={date} onChange={(e) => setDate(e.target.value)} />
          : <input className="input" type="month" value={month} onChange={(e) => setMonth(e.target.value)} />}
        {tab === 'Mark attendance' && <><button className="btn ghost sm" onClick={() => setAll('PRESENT')}>All present</button><button className="btn ghost sm" onClick={() => setAll('ABSENT')}>All absent</button></>}
      </div>
      <ErrorBox>{error}</ErrorBox>
      {!sections.length ? <Empty text="You have no sections assigned yet" /> : loading ? <Loading /> : tab === 'Mark attendance' ? (
        <>
          <div className="table-wrap"><table><thead><tr><th>Adm. No</th><th>Student</th><th>Status</th></tr></thead><tbody>
            {rows.map((r) => (
              <tr key={r.studentId}><td>{r.admissionNo}</td><td>{r.name}</td>
                <td><div className="att-seg">{STATUSES.map((s) => <button key={s} className={`${s} ${r.status === s ? 'on' : ''}`} onClick={() => setRows((l) => l.map((x) => (x.studentId === r.studentId ? { ...x, status: s } : x)))}>{s[0] + s.slice(1).toLowerCase()}</button>)}</div></td></tr>))}
          </tbody></table>{!rows.length && <Empty text="No students in this section" />}</div>
          {rows.length > 0 && <div className="pager"><span>{counts.map(([s, n]) => `${s.toLowerCase()}: ${n}`).join(' · ')}</span><button className="btn" disabled={saving} onClick={save}><Save size={16} /> {saving ? 'Saving…' : 'Save attendance'}</button></div>}
        </>
      ) : (
        <div className="table-wrap"><table><thead><tr><th>Student</th><th>Present</th><th>Absent</th><th>Late</th><th>Leave</th><th>Attendance %</th></tr></thead><tbody>
          {report.map((r) => <tr key={r.studentId}><td>{r.name}</td><td>{r.present}</td><td>{r.absent}</td><td>{r.late}</td><td>{r.leave}</td>
            <td style={{ minWidth: 140 }}><b>{r.percentage}%</b><div className="bar"><i style={{ width: `${r.percentage}%`, background: r.percentage >= 75 ? 'var(--ok)' : 'var(--bad)' }} /></div></td></tr>)}
        </tbody></table>{!report.length && <Empty text="No data for this month" />}</div>
      )}
    </div>
  );
}
