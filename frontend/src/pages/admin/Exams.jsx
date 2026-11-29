import { useEffect, useState } from 'react';
import { Plus, Send, Trash2 } from 'lucide-react';
import { Badge, Empty, ErrorBox, Field, Loading, Modal, PageHeader, Tabs, useToast } from '../../components/ui';
import Marks from '../teacher/Marks';
import api, { errMsg } from '../../services/api';
import useFetch from '../../hooks/useFetch';
import { fmtDate } from '../../utils/format';

export default function ExamsAdmin() {
  const toast = useToast();
  const [tab, setTab] = useState('Examinations');
  const { data: exams, loading, reload } = useFetch('/exams');
  const [classes, setClasses] = useState([]); const [subjects, setSubjects] = useState([]);
  const [form, setForm] = useState(null); const [err, setErr] = useState('');
  useEffect(() => { api.get('/classes').then((r) => setClasses(r.data)); api.get('/subjects').then((r) => setSubjects(r.data)); }, []);

  const setSub = (i, k, v) => setForm((f) => ({ ...f, subjects: f.subjects.map((s, j) => (j === i ? { ...s, [k]: v } : s)) }));
  const save = async () => {
    setErr('');
    if (!form.name || !form.classId || !form.startDate || !form.endDate) return setErr('Fill in name, class and dates');
    try {
      await api.post('/exams', { name: form.name, classId: Number(form.classId), startDate: form.startDate, endDate: form.endDate,
        subjects: form.subjects.map((s) => ({ subjectId: Number(s.subjectId), maxMarks: Number(s.maxMarks), passMarks: Number(s.passMarks), examDate: s.examDate || null })) });
      toast('Exam created'); setForm(null); reload();
    } catch (e) { setErr(errMsg(e)); }
  };
  const publish = async (e) => { try { await api.post(`/exams/${e.id}/publish`); toast('Results published'); reload(); } catch (x) { toast(errMsg(x), 'error'); } };

  return (
    <div>
      <PageHeader title="Exams & Results" sub="Schedule exams, enter marks, publish results">
        <button className="btn" onClick={() => { setErr(''); setForm({ name: '', classId: '', startDate: '', endDate: '', subjects: [{ subjectId: '', maxMarks: 100, passMarks: 35, examDate: '' }] }); }}><Plus size={16} /> New exam</button>
      </PageHeader>
      <Tabs tabs={['Examinations', 'Enter marks']} value={tab} onChange={setTab} />
      {tab === 'Enter marks' ? <Marks embedded /> : loading ? <Loading /> : !exams?.length ? <Empty text="No exams yet" /> : (
        <div className="grid g2">
          {exams.map((e) => (
            <div className="card" key={e.id}>
              <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8 }}><h3>{e.name}</h3>{e.published ? <Badge tone="ok">Published</Badge> : <Badge tone="warn">Draft</Badge>}</div>
              <small>{e.className} · {fmtDate(e.startDate)} – {fmtDate(e.endDate)}</small>
              <div style={{ margin: '12px 0' }}>{e.subjects.map((s) => <Badge key={s.id} tone="mute">{s.subjectName} /{s.maxMarks}</Badge>)}</div>
              {!e.published && <button className="btn sm" onClick={() => publish(e)}><Send size={14} /> Publish results</button>}
            </div>))}
        </div>)}
      {form && <Modal title="New examination" onClose={() => setForm(null)} footer={<><button className="btn ghost" onClick={() => setForm(null)}>Cancel</button><button className="btn" onClick={save}>Create</button></>}>
        <ErrorBox>{err}</ErrorBox>
        <div className="form-grid">
          <Field label="Exam name *" className="full"><input className="input" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="Mid-Term Exam" /></Field>
          <Field label="Class *"><select value={form.classId} onChange={(e) => setForm({ ...form, classId: e.target.value })}><option value="">— Select —</option>{classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}</select></Field>
          <span />
          <Field label="Starts *"><input className="input" type="date" value={form.startDate} onChange={(e) => setForm({ ...form, startDate: e.target.value })} /></Field>
          <Field label="Ends *"><input className="input" type="date" value={form.endDate} onChange={(e) => setForm({ ...form, endDate: e.target.value })} /></Field>
        </div>
        <h3 style={{ fontSize: 16, margin: '6px 0 10px' }}>Subjects</h3>
        {form.subjects.map((s, i) => (
          <div key={i} style={{ display: 'grid', gridTemplateColumns: '2fr 1fr 1fr 1.4fr auto', gap: 8, marginBottom: 8 }}>
            <select value={s.subjectId} onChange={(e) => setSub(i, 'subjectId', e.target.value)}><option value="">Subject</option>{subjects.map((x) => <option key={x.id} value={x.id}>{x.name}</option>)}</select>
            <input className="input" type="number" placeholder="Max" value={s.maxMarks} onChange={(e) => setSub(i, 'maxMarks', e.target.value)} />
            <input className="input" type="number" placeholder="Pass" value={s.passMarks} onChange={(e) => setSub(i, 'passMarks', e.target.value)} />
            <input className="input" type="date" value={s.examDate} onChange={(e) => setSub(i, 'examDate', e.target.value)} />
            <button className="icon-btn del" onClick={() => setForm({ ...form, subjects: form.subjects.filter((_, j) => j !== i) })}><Trash2 size={16} /></button>
          </div>))}
        <button className="btn ghost sm" onClick={() => setForm({ ...form, subjects: [...form.subjects, { subjectId: '', maxMarks: 100, passMarks: 35, examDate: '' }] })}><Plus size={14} /> Add subject</button>
      </Modal>}
    </div>
  );
}
