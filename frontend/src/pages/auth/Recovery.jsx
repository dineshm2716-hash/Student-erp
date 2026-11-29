import { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import api, { errMsg } from '../../services/api';
import { Logo } from '../../layouts/AppLayout';

const STRONG = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^\w\s]).{8,}$/;
export const strongMsg = 'Use 8+ characters with upper, lower, number and symbol';

function Shell({ title, sub, children }) {
  return (
    <div className="login-form" style={{ minHeight: '100vh', background: 'var(--paper)' }}>
      <div className="card login-box" style={{ padding: 28 }}>
        <div style={{ marginBottom: 12 }}><Logo /></div>
        <h2>{title}</h2><p>{sub}</p>{children}
        <p style={{ textAlign: 'center', marginTop: 16 }}><Link to="/login">← Back to sign in</Link></p>
      </div>
    </div>
  );
}

export function ForgotPassword() {
  const [email, setEmail] = useState('');
  const [msg, setMsg] = useState(''); const [err, setErr] = useState(''); const [busy, setBusy] = useState(false);
  const submit = async (e) => {
    e.preventDefault(); setErr(''); setMsg('');
    if (!/^\S+@\S+\.\S+$/.test(email)) return setErr('Enter a valid email address');
    setBusy(true);
    try { const { data } = await api.post('/auth/forgot-password', { email }); setMsg(data.message); }
    catch (x) { setErr(errMsg(x)); } finally { setBusy(false); }
  };
  return (
    <Shell title="Forgot password?" sub="We'll send a reset link that works for 30 minutes.">
      <form onSubmit={submit} noValidate>
        {err && <div className="alert">{err}</div>}{msg && <div className="alert ok">{msg}</div>}
        <div className="field"><label>Email</label><input className="input" value={email} onChange={(e) => setEmail(e.target.value)} /></div>
        <button className="btn" style={{ width: '100%', justifyContent: 'center' }} disabled={busy}>{busy ? 'Sending…' : 'Send reset link'}</button>
      </form>
    </Shell>
  );
}

export function ResetPassword() {
  const [params] = useSearchParams();
  const nav = useNavigate();
  const [pw, setPw] = useState(''); const [pw2, setPw2] = useState('');
  const [err, setErr] = useState(''); const [busy, setBusy] = useState(false);
  const submit = async (e) => {
    e.preventDefault(); setErr('');
    if (!STRONG.test(pw)) return setErr(strongMsg);
    if (pw !== pw2) return setErr('Passwords do not match');
    setBusy(true);
    try { await api.post('/auth/reset-password', { token: params.get('token'), newPassword: pw }); nav('/login'); }
    catch (x) { setErr(errMsg(x)); } finally { setBusy(false); }
  };
  return (
    <Shell title="Choose a new password" sub="This link can be used only once.">
      <form onSubmit={submit} noValidate>
        {err && <div className="alert">{err}</div>}
        <div className="field"><label>New password</label><input className="input" type="password" value={pw} onChange={(e) => setPw(e.target.value)} autoComplete="new-password" /></div>
        <div className="field"><label>Confirm password</label><input className="input" type="password" value={pw2} onChange={(e) => setPw2(e.target.value)} autoComplete="new-password" /></div>
        <button className="btn" style={{ width: '100%', justifyContent: 'center' }} disabled={busy}>{busy ? 'Saving…' : 'Reset password'}</button>
      </form>
    </Shell>
  );
}
