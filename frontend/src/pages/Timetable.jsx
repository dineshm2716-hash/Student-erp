import { useEffect, useState } from 'react';
import { Plus, X } from 'lucide-react';
import api, { errMsg } from '../services/api';
import useFetch from '../hooks/useFetch';
import useChildren from '../hooks/useChildren';
import { useAuth } from '../context/AuthContext';
import ChildPicker from '../components/ChildPicker';
import { Confirm, Empty, ErrorBox, Field, Loading, Modal, PageHeader, useToast } from '../components/ui';
import { DAYS } from '../utils/format';

export default function Timetable() {
  const { isAdmin, isTeacher } = useAuth();
  const toast = useToast();
  const kids = useChildren();
  const [sections, setSections] = useState([]); const [sectionId, setSectionId] = useState('');
  const [subjects, setSubjects] = useState([]); const [teachers, setTeachers] = useState([]);
  const [form, setForm] = useState(null); const [del, setDel] = useState(null); const [err, setErr] = useState('');

  useEffect(() => {
    if (isAdmin) { api.get('/sections').then((r) => { setSections(r.data); setSectionId(r.data[0]?.id ?? ''); }); api.get('/subjects').then((r) => setSubjects(r.data)); api.get('/teachers/all').then((r) => setTeachers(r.data)); }
  }, [isAdmin]);

  const url = isTeacher && !isAdmin ? '/timetable/me' : isAdmin ? (sectionId ? `/timetable/section/${sectionId}` : null) : kids.child ? `/timetable/section/${kids.child.sectionId}` : null;
  const { data, loading, error, reload } = useFetch(url);
  if (loading || kids.loading) return <Loading />;

  const slots = data || [];
  const periods = [...new Set(slots.map((s) => s.periodNo))].sort((a, b) => a - b);
  const rows = isAdmin ? [1, 2, 3, 4, 5, 6, 7, 8] : periods;
  const cell = (day, p) => slots.find((s) => s.dayOfWeek === day && s.periodNo === p);

  const save = async () => {
    setErr('');
    try { await api.post('/timetable', { sectionId: Number(sectionId), dayOfWeek: Number(form.day), periodNo: Number(form.period), startTime: form.start, endTime: form.end, subjectId: Number(form.subjectId), teacherId: Number(form.teacherId) }); toast('Period saved'); setForm(null); reload(); }
    catch (e) { setErr(errMsg(e)); }
  };

  return (
    <div>
      <PageHeader title="Timetable" sub={isTeacher && !isAdmin ? 'Your weekly teaching schedule' : 'Weekly class schedule'}>
        {isAdmin && <button className="btn" disabled={!sectionId} onClick={() => { setErr(''); setForm({ day: 1, period: 1, start: '09:00', end: '09:45', subjectId: '', teacherId: '' }); }}><Plus size={16} /> Add period</button>}
      </PageHeader>
      {isAdmin && <div className="toolbar"><select value={sectionId} onChange={(e) => setSectionId(e.target.value)}>{sections.map((s) => <option key={s.id} value={s.id}>{s.label}</option>)}</select></div>}
      <ChildPicker kids={kids.children} value={kids.childId} onChange={kids.setChildId} />
      <ErrorBox>{error}</ErrorBox>
      {!slots.length && !isAdmin ? <Empty text="No timetable has been published yet" /> : (
        <div className="table-wrap"><table className="tt"><thead><tr><th style={{ width: 70 }}>Period</th>{DAYS.slice(0, 6).map((d) => <th key={d}>{d}</th>)}</tr></thead><tbody>
          {rows.map((p) => (
            <tr key={p}><td><b>P{p}</b></td>
              {[1, 2, 3, 4, 5, 6].map((d) => { const c = cell(d, p); return (
                <td key={d}>{c && <div className="slot"><b>{c.subjectName}</b>{isTeacher && !isAdmin ? c.sectionName : c.teacherName}<br /><small>{c.startTime?.slice(0, 5)}–{c.endTime?.slice(0, 5)}</small>
                  {isAdmin && <button className="icon-btn del" aria-label="Remove" onClick={() => setDel(c)}><X size={14} /></button>}</div>}</td>); })}
            </tr>))}
        </tbody></table></div>)}
      {form && <Modal title="Add / replace period" onClose={() => setForm(null)} footer={<><button className="btn ghost" onClick={() => setForm(null)}>Cancel</button><button className="btn" onClick={save}>Save</button></>}>
        <ErrorBox>{err}</ErrorBox>
        <div className="form-grid">
          <Field label="Day"><select value={form.day} onChange={(e) => setForm({ ...form, day: e.target.value })}>{DAYS.map((d, i) => <option key={d} value={i + 1}>{d}</option>)}</select></Field>
          <Field label="Period no."><input className="input" type="number" min="1" max="12" value={form.period} onChange={(e) => setForm({ ...form, period: e.target.value })} /></Field>
          <Field label="Starts"><input className="input" type="time" value={form.start} onChange={(e) => setForm({ ...form, start: e.target.value })} /></Field>
          <Field label="Ends"><input className="input" type="time" value={form.end} onChange={(e) => setForm({ ...form, end: e.target.value })} /></Field>
          <Field label="Subject *"><select value={form.subjectId} onChange={(e) => setForm({ ...form, subjectId: e.target.value })}><option value="">— Select —</option>{subjects.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}</select></Field>
          <Field label="Teacher *"><select value={form.teacherId} onChange={(e) => setForm({ ...form, teacherId: e.target.value })}><option value="">— Select —</option>{teachers.map((t) => <option key={t.id} value={t.id}>{t.fullName}</option>)}</select></Field>
        </div></Modal>}
      {del && <Confirm message={`Remove ${del.subjectName} (P${del.periodNo})?`} onCancel={() => setDel(null)} onConfirm={async () => { await api.delete(`/timetable/${del.id}`); setDel(null); toast('Period removed'); reload(); }} />}
    </div>
  );
}
