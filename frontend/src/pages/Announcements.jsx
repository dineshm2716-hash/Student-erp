import { CalendarDays } from 'lucide-react';
import CrudPage from '../components/CrudPage';
import { Badge } from '../components/ui';
import { useAuth } from '../context/AuthContext';
import { fmtDate } from '../utils/format';

export default function Announcements() {
  const { isAdmin } = useAuth();
  const fields = [
    { name: 'title', label: 'Title', required: true, full: true }, { name: 'body', label: 'Message', type: 'textarea', required: true },
    { name: 'audience', label: 'Audience', type: 'select', required: true, options: ['ALL', 'STUDENTS', 'TEACHERS', 'PARENTS'].map((a) => ({ value: a, label: a })) },
    { name: 'eventDate', label: 'Event date (optional)', type: 'date' }, { name: 'published', label: 'Published', type: 'checkbox', hint: 'Visible to the audience' },
  ];
  return (
    <CrudPage title="Announcements" subtitle="Notices and school events" endpoint="/announcements" readOnly={!isAdmin} fields={fields} addLabel="New notice"
      toForm={(a) => a} deleteMessage="This announcement will be deleted."
      columns={[{ key: 'title', label: 'Notice', sortable: true, render: (a) => <div><b>{a.title}</b><small style={{ display: 'block', color: 'var(--muted)', maxWidth: 420 }}>{a.body}</small></div> },
        { key: 'audience', label: 'For', render: (a) => <Badge>{a.audience}</Badge> },
        { key: 'eventDate', label: 'Event', render: (a) => (a.eventDate ? <span><CalendarDays size={13} /> {fmtDate(a.eventDate)}</span> : '—') },
        { key: 'published', label: 'Status', render: (a) => (a.published ? <Badge tone="ok">Live</Badge> : <Badge tone="mute">Draft</Badge>) },
        { key: 'createdAt', label: 'Posted', render: (a) => fmtDate(a.createdAt) }]} />
  );
}
