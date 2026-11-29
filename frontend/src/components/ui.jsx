import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { AlertTriangle, CheckCircle2, ChevronLeft, ChevronRight, Inbox, X } from 'lucide-react';

/* ---------- toasts ---------- */
const ToastCtx = createContext({ toast: () => {} });
export const useToast = () => useContext(ToastCtx).toast;
export function ToastProvider({ children }) {
  const [items, setItems] = useState([]);
  const toast = useCallback((message, type = 'success') => {
    const id = Math.random();
    setItems((l) => [...l, { id, message, type }]);
    setTimeout(() => setItems((l) => l.filter((t) => t.id !== id)), 3800);
  }, []);
  return (
    <ToastCtx.Provider value={{ toast }}>
      {children}
      <div className="toasts" aria-live="polite">
        {items.map((t) => (
          <div key={t.id} className={`toast ${t.type}`}>
            {t.type === 'error' ? <AlertTriangle size={18} /> : <CheckCircle2 size={18} />} {t.message}
          </div>
        ))}
      </div>
    </ToastCtx.Provider>
  );
}

/* ---------- small pieces ---------- */
export const Loading = ({ full }) => <div className={`center ${full ? 'full-screen' : ''}`}><div className="spinner" /></div>;
export const Empty = ({ text = 'Nothing here yet' }) => <div className="center"><Inbox size={30} />{text}</div>;
export const ErrorBox = ({ children }) => (children ? <div className="alert" role="alert">{children}</div> : null);
export const Badge = ({ tone, children }) => <span className={`badge ${tone || ''}`}>{children}</span>;
export const PageHeader = ({ title, sub, children }) => (
  <div className="page-head">
    <div><h1><span className="hl">{title}</span></h1>{sub && <p>{sub}</p>}</div>
    <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>{children}</div>
  </div>
);
export const StatCard = ({ icon: Icon, label, value, hint, tone }) => (
  <div className="stat" style={tone ? { '--tone': tone } : undefined}>
    {Icon && <div className="ico"><Icon size={18} /></div>}
    <div className="num">{value}</div><div className="lbl">{label}</div>{hint && <div className="hint">{hint}</div>}
  </div>
);
export const Field = ({ label, error, children, className = '' }) => (
  <div className={`field ${className}`}>{label && <label>{label}</label>}{children}{error && <span className="err">{error}</span>}</div>
);
export const Tabs = ({ tabs, value, onChange }) => (
  <div className="tabs" role="tablist">{tabs.map((t) => <button key={t} className={value === t ? 'on' : ''} onClick={() => onChange(t)}>{t}</button>)}</div>
);

/* ---------- modal + confirm ---------- */
export function Modal({ title, onClose, children, footer, small }) {
  useEffect(() => {
    const h = (e) => e.key === 'Escape' && onClose();
    window.addEventListener('keydown', h);
    return () => window.removeEventListener('keydown', h);
  }, [onClose]);
  return (
    <div className="overlay" onMouseDown={(e) => e.target === e.currentTarget && onClose()}>
      <div className={`modal ${small ? 'sm' : ''}`} role="dialog" aria-modal="true" aria-label={title}>
        <header><h3>{title}</h3><button className="icon-btn" onClick={onClose} aria-label="Close"><X size={18} /></button></header>
        <div className="body">{children}</div>
        {footer && <footer>{footer}</footer>}
      </div>
    </div>
  );
}
export const Confirm = ({ message, onConfirm, onCancel, busy }) => (
  <Modal small title="Please confirm" onClose={onCancel} footer={<>
    <button className="btn ghost" onClick={onCancel}>Cancel</button>
    <button className="btn danger" disabled={busy} onClick={onConfirm}>Yes, continue</button></>}>
    <p style={{ margin: 0 }}>{message}</p>
  </Modal>
);

/* ---------- pager ---------- */
export const Pager = ({ page, size, total, onPage }) => {
  const pages = Math.max(1, Math.ceil(total / size));
  const from = total === 0 ? 0 : page * size + 1;
  return (
    <div className="pager">
      <span>Showing {from}–{Math.min(total, (page + 1) * size)} of {total}</span>
      <div>
        <button className="btn ghost sm" disabled={page === 0} onClick={() => onPage(page - 1)}><ChevronLeft size={14} /></button>
        <span>Page {page + 1} / {pages}</span>
        <button className="btn ghost sm" disabled={page + 1 >= pages} onClick={() => onPage(page + 1)}><ChevronRight size={14} /></button>
      </div>
    </div>
  );
};
