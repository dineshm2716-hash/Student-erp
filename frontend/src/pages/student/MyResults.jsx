import { Printer } from 'lucide-react';
import useFetch from '../../hooks/useFetch';
import useChildren from '../../hooks/useChildren';
import ChildPicker from '../../components/ChildPicker';
import { Badge, Empty, ErrorBox, Loading, PageHeader } from '../../components/ui';

export default function MyResults() {
  const { children, childId, setChildId, loading: lc } = useChildren();
  const { data: rc, loading, error } = useFetch(childId ? `/exams/results/student/${childId}` : null);
  if (lc || loading) return <Loading />;
  if (!childId) return <Empty text="No student record is linked to your account" />;
  return (
    <div>
      <PageHeader title="Results" sub="Published examination results and report cards">{rc?.exams.length > 0 && <button className="btn" onClick={() => window.print()}><Printer size={16} /> Print / PDF</button>}</PageHeader>
      <ChildPicker kids={children} value={childId} onChange={setChildId} />
      <ErrorBox>{error}</ErrorBox>
      {rc && (!rc.exams.length ? <Empty text="No published results yet" /> : (
        <div className="printable print-doc">
          <h2 className="hl" style={{ display: 'inline-block' }}>Report card</h2>
          <p style={{ margin: '6px 0 18px' }}><b>{rc.studentName}</b> · {rc.admissionNo} · {rc.sectionName}</p>
          {rc.exams.map((e) => (
            <div className="card" key={e.examId} style={{ marginBottom: 16 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 8 }}><h3>{e.examName}</h3>
                <div><Badge tone={e.passed ? 'ok' : 'bad'}>{e.passed ? 'PASS' : 'FAIL'}</Badge> <Badge>Grade {e.grade}</Badge></div></div>
              <table><thead><tr><th>Subject</th><th>Marks</th><th>Out of</th><th>Grade</th></tr></thead><tbody>
                {e.subjects.map((s) => <tr key={s.subject}><td>{s.subject}</td><td>{s.marks}</td><td>{s.max}</td><td>{s.grade}</td></tr>)}
                <tr><td><b>Total</b></td><td><b>{e.total}</b></td><td><b>{e.max}</b></td><td><b>{e.percentage}%</b></td></tr></tbody></table>
            </div>))}
        </div>))}
    </div>
  );
}
