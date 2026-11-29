import { useEffect, useState } from 'react';
import { Power } from 'lucide-react';
import CrudPage from '../../components/CrudPage';
import { Badge, useToast } from '../../components/ui';
import api, { errMsg } from '../../services/api';
import { useAuth } from '../../context/AuthContext';

export default function UsersPage() {
  const { roles } = useAuth();
  const toast = useToast();
  const [lists, setLists] = useState({ STUDENT: [], TEACHER: [], PARENT: [] });
  useEffect(() => {
    Promise.all([api.get('/students', { params: { size: 200 } }), api.get('/teachers', { params: { size: 200 } }), api.get('/parents')]).then(([s, t, p]) =>
      setLists({
        STUDENT: s.data.content.map((x) => ({ value: x.id, label: `${x.firstName} ${x.lastName} (${x.admissionNo})` })),
        TEACHER: t.data.content.map((x) => ({ value: x.id, label: `${x.fullName} (${x.employeeId})` })),
        PARENT: p.data.map((x) => ({ value: x.id, label: x.fullName })),
      }));
  }, []);
  const superAdmin = roles.includes('SUPER_ADMIN');
  const roleOptions = ['TEACHER', 'STUDENT', 'PARENT', ...(superAdmin ? ['ADMIN'] : [])].map((r) => ({ value: r, label: r }));
  // one dropdown lists every record a login can be linked to; the server checks it matches the chosen role

  const fields = [
    { name: 'fullName', label: 'Full name', required: true }, { name: 'email', label: 'Email', type: 'email', required: true },
    { name: 'username', label: 'Username', required: true, minLength: 3 }, { name: 'password', label: 'Temporary password', type: 'password', required: true, minLength: 8 },
    { name: 'role', label: 'Role', type: 'select', required: true, options: roleOptions },
    { name: 'linkedId', label: 'Linked record ID', type: 'number', placeholder: 'ID of student / teacher / parent (see lists)' },
  ];
  return (
    <div>
      <CrudPage title="User Accounts" subtitle="Create logins and link them to students, teachers or parents" endpoint="/users" fields={fields} canEdit={false} canDelete={false} addLabel="Create account"
        columns={[{ key: 'fullName', label: 'Name', sortable: true }, { key: 'username', label: 'Username' }, { key: 'email', label: 'Email' }, { key: 'role', label: 'Role', render: (u) => <Badge>{u.role}</Badge> },
          { key: 'enabled', label: 'Status', render: (u) => (u.enabled ? <Badge tone="ok">Active</Badge> : <Badge tone="bad">Disabled</Badge>) }]}
        rowActions={(u, reload) => (
          <button className="icon-btn" title={u.enabled ? 'Deactivate' : 'Activate'} onClick={async () => {
            try { await api.patch(`/users/${u.id}/status`, { enabled: !u.enabled }); toast(u.enabled ? 'Account deactivated' : 'Account activated'); reload(); } catch (e) { toast(errMsg(e), 'error'); }
          }}><Power size={16} /></button>)} />
      <div className="card" style={{ marginTop: 18 }}>
        <h3>Record IDs for linking</h3>
        <small>Use the number in front of the name when filling “Linked record ID”. Students: link STUDENT accounts · Teachers: TEACHER accounts · Parents: PARENT accounts.</small>
        <div style={{ columns: 2, marginTop: 10, fontSize: 13 }}>
          {['STUDENT', 'TEACHER', 'PARENT'].flatMap((k) => lists[k].map((o) => <div key={k + o.value}><Badge tone="mute">{k[0]}{o.value}</Badge> {o.label}</div>))}
        </div>
      </div>
    </div>
  );
}
