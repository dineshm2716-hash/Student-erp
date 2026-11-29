import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Eye, EyeOff, LogIn } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { errMsg } from '../../services/api';
import { Logo } from '../../layouts/AppLayout';

export default function Login() {
  const { login, user } = useAuth();
  const nav = useNavigate();
  const loc = useLocation();
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [show, setShow] = useState(false);
  const [error, setError] = useState('');
  const [fieldErr, setFieldErr] = useState({});
  const [busy, setBusy] = useState(false);

  if (user) setTimeout(() => nav('/dashboard', { replace: true }), 0);

  const submit = async (e) => {
    e.preventDefault();
    const fe = {};
    if (!identifier.trim()) fe.identifier = 'Enter your username or email';
    if (!password) fe.password = 'Enter your password';
    setFieldErr(fe); setError('');
    if (Object.keys(fe).length) return;
    setBusy(true);
    try { await login(identifier.trim(), password); nav(loc.state?.from?.pathname || '/dashboard', { replace: true }); }
    catch (err) { setError(errMsg(err)); }
    finally { setBusy(false); }
  };

  return (
    <div className="login">
      <section className="login-hero">
        <div className="brand" style={{ padding: 0 }}><Logo size={40} /><div>ChalkLine<small>School ERP</small></div></div>
        <div style={{ position: 'relative', zIndex: 1 }}>
          <h1>Every register. Every report. <span style={{ color: 'var(--accent)' }}>One desk.</span></h1>
          <p>Attendance, fees, exams and timetables for your whole school community — secure, simple and always in sync.</p>
        </div>
        <div className="pills"><span>Admins</span><span>Teachers</span><span>Students</span><span>Parents</span></div>
      </section>
      <section className="login-form">
        <form className="login-box" onSubmit={submit} noValidate>
          <h2>Welcome back</h2>
          <p>Sign in to continue to your dashboard.</p>
          {error && <div className="alert" role="alert">{error}</div>}
          <div className="field">
            <label htmlFor="id">Username or email</label>
            <input id="id" className={`input ${fieldErr.identifier ? 'bad' : ''}`} value={identifier} onChange={(e) => setIdentifier(e.target.value)} autoComplete="username" />
            {fieldErr.identifier && <span className="err">{fieldErr.identifier}</span>}
          </div>
          <div className="field">
            <label htmlFor="pw">Password</label>
            <div className="pw">
              <input id="pw" className={`input ${fieldErr.password ? 'bad' : ''}`} type={show ? 'text' : 'password'} value={password} onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" />
              <button type="button" className="icon-btn" onClick={() => setShow(!show)} aria-label="Show password">{show ? <EyeOff size={18} /> : <Eye size={18} />}</button>
            </div>
            {fieldErr.password && <span className="err">{fieldErr.password}</span>}
          </div>
          <button className="btn" style={{ width: '100%', justifyContent: 'center' }} disabled={busy}><LogIn size={16} /> {busy ? 'Signing in…' : 'Sign in'}</button>
          <p style={{ textAlign: 'center', marginTop: 16 }}><Link to="/forgot-password">Forgot password?</Link></p>
          {import.meta.env.DEV && (
            <div className="demo">Demo accounts (dev only, password <b>Chalk@123</b>):<br />
              {['superadmin', 'admin', 'teacher', 'student', 'parent'].map((u) => <button type="button" key={u} onClick={() => { setIdentifier(u); setPassword('Chalk@123'); }}>{u}</button>)}
            </div>)}
        </form>
      </section>
    </div>
  );
}
