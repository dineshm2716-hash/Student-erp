import { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import api, { errMsg } from '../services/api';
import { ErrorBox, PageHeader, useToast } from '../components/ui';
import { strongMsg } from './auth/Recovery';

export default function Profile() {
  const { user } = useAuth();
  const toast = useToast();
  const [f, setF] = useState({ currentPassword: '', newPassword: '', confirm: '' });
  const [err, setErr] = useState(''); const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });
  const submit = async (e) => {
    e.preventDefault(); setErr('');
    if (!f.currentPassword) return setErr('Enter your current password');
    if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^\w\s]).{8,}$/.test(f.newPassword)) return setErr(strongMsg);
    if (f.newPassword !== f.confirm) return setErr('New passwords do not match');
    setBusy(true);
    try { await api.post('/auth/change-password', { currentPassword: f.currentPassword, newPassword: f.newPassword }); toast('Password changed'); setF({ currentPassword: '', newPassword: '', confirm: '' }); }
    catch (x) { setErr(errMsg(x)); } finally { setBusy(false); }
  };
  return (
    <div>
      <PageHeader title="Profile" sub="Your account and password" />
      <div className="grid g2">
        <div className="card"><h3>Account</h3>
          <div className="list-item"><small>Name</small><b>{user.fullName}</b></div>
          <div className="list-item"><small>Username</small><b>{user.username}</b></div>
          <div className="list-item"><small>Email</small><b>{user.email}</b></div>
          <div className="list-item"><small>Role</small><b>{user.roles.join(', ')}</b></div>
        </div>
        <form className="card" onSubmit={submit} noValidate><h3>Change password</h3>
          <ErrorBox>{err}</ErrorBox>
          <div className="field"><label>Current password</label><input className="input" type="password" value={f.currentPassword} onChange={set('currentPassword')} autoComplete="current-password" /></div>
          <div className="field"><label>New password</label><input className="input" type="password" value={f.newPassword} onChange={set('newPassword')} autoComplete="new-password" /></div>
          <div className="field"><label>Confirm new password</label><input className="input" type="password" value={f.confirm} onChange={set('confirm')} autoComplete="new-password" /></div>
          <button className="btn" disabled={busy}>{busy ? 'Saving…' : 'Update password'}</button>
        </form>
      </div>
    </div>
  );
}
