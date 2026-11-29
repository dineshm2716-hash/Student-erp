import CrudPage from '../../components/CrudPage';
import { initials } from '../../utils/format';

const fields = [
  { name: 'employeeId', label: 'Teacher ID', required: true }, { name: 'fullName', label: 'Full name', required: true },
  { name: 'email', label: 'Email', type: 'email' }, { name: 'phone', label: 'Phone' },
  { name: 'qualification', label: 'Qualification' }, { name: 'subject', label: 'Main subject' },
  { name: 'experienceYears', label: 'Experience (years)', type: 'number' },
];
const columns = [
  { key: 'employeeId', label: 'ID' },
  { key: 'fullName', label: 'Teacher', sortable: true, render: (t) => <div className="cell-user"><div className="avatar">{initials(t.fullName)}</div><div>{t.fullName}<small>{t.email}</small></div></div> },
  { key: 'subject', label: 'Subject' }, { key: 'qualification', label: 'Qualification' },
  { key: 'experienceYears', label: 'Exp.', render: (t) => (t.experienceYears != null ? `${t.experienceYears} yrs` : '—') },
  { key: 'assigned', label: 'Assigned classes', render: (t) => t.assigned || '—' },
];
export default function Teachers() {
  return <CrudPage title="Teachers" subtitle="Staff directory and class assignments" endpoint="/teachers" columns={columns} fields={fields} addLabel="Add teacher" deleteMessage="This teacher will be archived." />;
}
