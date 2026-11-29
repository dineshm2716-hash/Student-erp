import { useEffect, useState } from 'react';
import { Eye } from 'lucide-react';
import CrudPage from '../../components/CrudPage';
import { Modal } from '../../components/ui';
import api from '../../services/api';
import { useAuth } from '../../context/AuthContext';
import { fmtDate, initials } from '../../utils/format';

export default function Students() {
  const { isAdmin } = useAuth();
  const [classes, setClasses] = useState([]);
  const [sections, setSections] = useState([]);
  const [classId, setClassId] = useState('');
  const [sectionId, setSectionId] = useState('');
  const [view, setView] = useState(null);
  useEffect(() => { api.get('/classes').then((r) => setClasses(r.data)); api.get('/sections').then((r) => setSections(r.data)); }, []);

  const fields = [
    { name: 'admissionNo', label: 'Admission No', required: true },
    { name: 'firstName', label: 'First name', required: true }, { name: 'lastName', label: 'Last name', required: true },
    { name: 'dob', label: 'Date of birth', type: 'date', required: true },
    { name: 'gender', label: 'Gender', type: 'select', required: true, options: ['Male', 'Female', 'Other'].map((g) => ({ value: g, label: g })) },
    { name: 'sectionId', label: 'Class & section', type: 'select', numeric: true, required: true, options: sections.map((s) => ({ value: s.id, label: s.label })) },
    { name: 'admissionDate', label: 'Admission date', type: 'date' }, { name: 'contact', label: 'Contact number' },
    { name: 'address', label: 'Address', type: 'textarea' }, { name: 'photoUrl', label: 'Photo URL', full: true, placeholder: 'https://…' },
    { name: 'parentName', label: 'Parent / guardian name' }, { name: 'parentPhone', label: 'Parent phone' },
    { name: 'parentEmail', label: 'Parent email', type: 'email', full: true },
  ];
  const columns = [
    { key: 'admissionNo', label: 'Adm. No', sortable: true },
    { key: 'firstName', label: 'Student', sortable: true, render: (s) => (
      <div className="cell-user"><div className="avatar">{s.photoUrl ? <img src={s.photoUrl} alt="" /> : initials(`${s.firstName} ${s.lastName}`)}</div><div>{s.firstName} {s.lastName}<small>{s.gender}</small></div></div>) },
    { key: 'className', label: 'Class', render: (s) => `${s.className} - ${s.sectionName}` },
    { key: 'contact', label: 'Contact' }, { key: 'parentName', label: 'Parent' },
  ];
  const shown = sections.filter((s) => !classId || String(s.classId) === classId);

  return (
    <>
      <CrudPage title="Students" subtitle="Admissions, profiles and class placement" endpoint="/students" columns={columns} fields={fields}
        params={{ classId: classId || 0, sectionId: sectionId || 0 }} readOnly={!isAdmin} deleteMessage="This student will be archived (history is kept)." addLabel="Admit student"
        toolbar={<>
          <select value={classId} onChange={(e) => { setClassId(e.target.value); setSectionId(''); }} aria-label="Filter by class"><option value="">All classes</option>{classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}</select>
          <select value={sectionId} onChange={(e) => setSectionId(e.target.value)} aria-label="Filter by section"><option value="">All sections</option>{shown.map((s) => <option key={s.id} value={s.id}>{s.label}</option>)}</select></>}
        rowActions={(s) => <button className="icon-btn" title="View profile" onClick={() => setView(s)}><Eye size={16} /></button>} />
      {view && (
        <Modal title="Student profile" onClose={() => setView(null)}>
          <div className="cell-user" style={{ marginBottom: 16 }}><div className="avatar" style={{ width: 64, height: 64, fontSize: 22 }}>{view.photoUrl ? <img src={view.photoUrl} alt="" /> : initials(`${view.firstName} ${view.lastName}`)}</div>
            <div><h3>{view.firstName} {view.lastName}</h3><small>{view.admissionNo} · {view.className} - {view.sectionName}</small></div></div>
          <div className="form-grid">
            {[['Date of birth', fmtDate(view.dob)], ['Gender', view.gender], ['Admitted', fmtDate(view.admissionDate)], ['Contact', view.contact], ['Parent', view.parentName], ['Parent phone', view.parentPhone], ['Parent email', view.parentEmail], ['Address', view.address]]
              .map(([k, v]) => <div className="list-item" key={k}><small>{k}</small><b>{v || '—'}</b></div>)}
          </div>
        </Modal>)}
    </>
  );
}
