import { useEffect, useState } from 'react';
import CrudPage from '../../components/CrudPage';
import { Badge, PageHeader, Tabs } from '../../components/ui';
import api from '../../services/api';
import { fmtDate } from '../../utils/format';

export default function Academics() {
  const [tab, setTab] = useState('Classes');
  const [ref, setRef] = useState({ years: [], subjects: [], classes: [], teachers: [] });
  const [tick, setTick] = useState(0);
  useEffect(() => {
    Promise.all([api.get('/academic-years'), api.get('/subjects'), api.get('/classes'), api.get('/teachers/all')])
      .then(([y, s, c, t]) => setRef({ years: y.data, subjects: s.data, classes: c.data, teachers: t.data }));
  }, [tab, tick]);
  const opt = (list, label) => list.map((x) => ({ value: x.id, label: label(x) }));
  const common = { embedded: true, canDelete: false, searchable: false, pageSize: 8 };

  return (
    <div>
      <PageHeader title="Classes & Subjects" sub="Academic years, classes, sections, subjects and class teachers" />
      <Tabs tabs={['Classes', 'Sections', 'Subjects', 'Academic years']} value={tab} onChange={(t) => { setTab(t); setTick((n) => n + 1); }} />
      {tab === 'Classes' && <CrudPage {...common} title="Classes" endpoint="/classes" addLabel="Add class"
        columns={[{ key: 'name', label: 'Class', sortable: true }, { key: 'academicYearName', label: 'Academic year' }, { key: 'subjects', label: 'Subjects' }]}
        fields={[{ name: 'name', label: 'Class name', required: true, placeholder: 'Grade 9' }, { name: 'academicYearId', label: 'Academic year', type: 'select', numeric: true, options: opt(ref.years, (y) => y.name) },
          { name: 'subjectIds', label: 'Subjects (Ctrl/Cmd-click for many)', type: 'multiselect', options: opt(ref.subjects, (s) => s.name), full: true }]} />}
      {tab === 'Sections' && <CrudPage {...common} title="Sections" endpoint="/sections" addLabel="Add section"
        columns={[{ key: 'label', label: 'Section', sortable: true }, { key: 'classTeacherName', label: 'Class teacher' }]}
        fields={[{ name: 'classId', label: 'Class', type: 'select', numeric: true, required: true, options: opt(ref.classes, (c) => c.name) }, { name: 'name', label: 'Section name', required: true, placeholder: 'A' },
          { name: 'classTeacherId', label: 'Class teacher', type: 'select', numeric: true, options: opt(ref.teachers, (t) => t.fullName), full: true }]} />}
      {tab === 'Subjects' && <CrudPage {...common} title="Subjects" endpoint="/subjects" addLabel="Add subject"
        columns={[{ key: 'name', label: 'Subject', sortable: true }, { key: 'code', label: 'Code' }]}
        fields={[{ name: 'name', label: 'Subject name', required: true }, { name: 'code', label: 'Code', required: true, placeholder: 'MATH' }]} />}
      {tab === 'Academic years' && <CrudPage {...common} title="Academic years" endpoint="/academic-years" addLabel="Add year"
        columns={[{ key: 'name', label: 'Year' }, { key: 'startDate', label: 'Starts', render: (y) => fmtDate(y.startDate) }, { key: 'endDate', label: 'Ends', render: (y) => fmtDate(y.endDate) },
          { key: 'currentYear', label: 'Status', render: (y) => (y.currentYear ? <Badge tone="ok">Current</Badge> : <Badge tone="mute">Past/Future</Badge>) }]}
        fields={[{ name: 'name', label: 'Name', required: true, placeholder: '2027-2028' }, { name: 'startDate', label: 'Start date', type: 'date', required: true },
          { name: 'endDate', label: 'End date', type: 'date', required: true }, { name: 'currentYear', label: 'Current year', type: 'checkbox', hint: 'Mark as the current academic year' }]} />}
    </div>
  );
}
