import { useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { LogOut, Menu } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { pages } from '../routes/config';
import { initials } from '../utils/format';

export const Logo = ({ size = 34 }) => (
  <svg width={size} height={size} viewBox="0 0 64 64" aria-hidden="true">
    <rect width="64" height="64" rx="14" fill="#f5b83d" />
    <path d="M14 44 L30 20 L38 32 L50 14" stroke="#0f1f4a" strokeWidth="6" strokeLinecap="round" strokeLinejoin="round" fill="none" />
  </svg>
);

export default function AppLayout() {
  const { user, roles, logout } = useAuth();
  const [open, setOpen] = useState(false);
  const nav = useNavigate();
  const loc = useLocation();
  const items = pages.filter((p) => p.roles.some((r) => roles.includes(r)));
  const current = items.find((p) => loc.pathname.startsWith('/' + p.path));
  const roleLabel = roles[0]?.replace('_', ' ').toLowerCase();

  return (
    <div className="app">
      <aside className={`sidebar ${open ? 'open' : ''}`}>
        <div className="brand"><Logo /><div>ChalkLine<small>School ERP</small></div></div>
        <nav className="nav">
          {items.map((p) => (
            <NavLink key={p.path} to={'/' + p.path} onClick={() => setOpen(false)}><p.icon size={18} /> {p.label}</NavLink>
          ))}
        </nav>
        <div className="side-user">
          <div className="avatar">{initials(user.fullName)}</div>
          <div style={{ flex: 1, minWidth: 0 }}><b>{user.fullName}</b><span style={{ textTransform: 'capitalize' }}>{roleLabel}</span></div>
          <button className="icon-btn" style={{ color: '#c9d3f5' }} title="Sign out" onClick={async () => { await logout(); nav('/login'); }}><LogOut size={18} /></button>
        </div>
      </aside>
      <div className={`scrim ${open ? 'show' : ''}`} onClick={() => setOpen(false)} />
      <div className="main">
        <header className="topbar">
          <button className="icon-btn burger" onClick={() => setOpen(true)} aria-label="Open menu"><Menu size={22} /></button>
          <strong style={{ fontFamily: 'var(--serif)', fontSize: 18, color: 'var(--ink)' }}>{current?.label ?? 'ChalkLine'}</strong>
          <span className="date">{new Date().toLocaleDateString('en-GB', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })}</span>
        </header>
        <main className="content"><Outlet /></main>
      </div>
    </div>
  );
}
