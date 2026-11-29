import { useEffect, useState } from 'react';
import { Save } from 'lucide-react';
import api, { errMsg } from '../../services/api';
import { Empty, ErrorBox, Loading, PageHeader, useToast } from '../../components/ui';

export default function Marks({ embedded }) {
  const toast = useToast();
  const [exams, setExams] = useState([]); const [sections, setSections] = useState([]);
  const [examId, setExamId] = useState(''); const [esId, setEsId] = useState(''); const [sectionId, setSectionId] = useState('');
  const [rows, setRows] = useState([]); const [loading, setLoading] = useState(false); const [error, setError] = useState('');
  useEffect(() => { api.get('/exams').then((r) => setExams(r.data)); api.get('/sections').then((r) => { setSections(r.data); setSectionId(r.data[0]?.id ?? ''); }); }, []);
  const exam = exams.find((e) => String(e.id) === String(examId));
  const es = exam?.subjects.find((s) => String(s.id) === String(esId));
  const sectionList = sections.filter((s) => !exam || s.classId === exam.classId);

  useEffect(() => {
    if (!esId || !sectionId) { setRows([]); return; }
    setLoading(true); setError('');
    api.get('/exams/marks', { params: { examSubjectId: esId, sectionId } }).then((r) => setRows(r.data)).catch((e) => setError(errMsg(e))).finally(() => setLoading(false));
  }, [esId, sectionId]);

  const save = async () => {
    const bad = rows.find((r) => r.marks !== '' && r.marks != null && (Number(r.marks) < 0 || Number(r.marks) > es.maxMarks));
    if (bad) return toast(`Marks for ${bad.name} must be between 0 and ${es.maxMarks}`, 'error');
    try { await api.post('/exams/results', { examSubjectId: Number(esId), entries: rows.map((r) => ({ studentId: r.studentId, marks: r.marks === '' || r.marks == null ? null : Number(r.marks) })) }); toast('Marks saved'); }
    catch (e) { toast(errMsg(e), 'error'); }
  };
  return (
    <div>
      {!embedded && <PageHeader title="Enter marks" sub="Record exam marks for your students" />}
      <div className="toolbar">
        <select value={examId} onChange={(e) => { setExamId(e.target.value); setEsId(''); }}><option value="">Choose exam</option>{exams.map((e) => <option key={e.id} value={e.id}>{e.name} · {e.className}</option>)}</select>
        <select value={esId} onChange={(e) => setEsId(e.target.value)} disabled={!exam}><option value="">Choose subject</option>{exam?.subjects.map((s) => <option key={s.id} value={s.id}>{s.subjectName} (max {s.maxMarks})</option>)}</select>
        <select value={sectionId} onChange={(e) => setSectionId(e.target.value)}>{sectionList.map((s) => <option key={s.id} value={s.id}>{s.label}</option>)}</select>
      </div>
      <ErrorBox>{error}</ErrorBox>
      {loading ? <Loading /> : !esId ? <Empty text="Pick an exam and subject to begin" /> : (
        <>
          <div className="table-wrap"><table><thead><tr><th>Adm. No</th><th>Student</th><th style={{ width: 160 }}>Marks / {es.maxMarks}</th></tr></thead><tbody>
            {rows.map((r, i) => <tr key={r.studentId}><td>{r.admissionNo}</td><td>{r.name}</td>
              <td><input className="input" type="number" min="0" max={es.maxMarks} value={r.marks ?? ''} onChange={(e) => setRows((l) => l.map((x, j) => (j === i ? { ...x, marks: e.target.value } : x)))} /></td></tr>)}
          </tbody></table>{!rows.length && <Empty text="No students" />}</div>
          {rows.length > 0 && <div className="pager"><span>Pass mark: {es.passMarks}</span><button className="btn" onClick={save}><Save size={16} /> Save marks</button></div>}
        </>)}
    </div>
  );
}
