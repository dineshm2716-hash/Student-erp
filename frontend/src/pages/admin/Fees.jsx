import { useEffect, useState } from 'react';
import { Receipt as ReceiptIcon, Wallet } from 'lucide-react';
import CrudPage from '../../components/CrudPage';
import { Badge, ErrorBox, Field, Modal, PageHeader, Tabs, useToast } from '../../components/ui';
import ReceiptModal from '../../components/ReceiptModal';
import api, { errMsg } from '../../services/api';
import { fmtDate, money } from '../../utils/format';

export const statusBadge = (s) => <Badge tone={s === 'PAID' ? 'ok' : s === 'PARTIAL' ? 'warn' : 'bad'}>{s}</Badge>;

export default function FeesAdmin() {
  const toast = useToast();
  const [tab, setTab] = useState('Dues & payments');
  const [status, setStatus] = useState('ALL');
  const [cats, setCats] = useState([]);
  const [sections, setSections] = useState([]);
  const [students, setStudents] = useState([]);
  const [pay, setPay] = useState(null);
  const [receipt, setReceipt] = useState(null);
  const [assign, setAssign] = useState(null);
  const [err, setErr] = useState('');
  const [tick, setTick] = useState(0);
  useEffect(() => {
    api.get('/fees/categories').then((r) => setCats(r.data)); api.get('/sections').then((r) => setSections(r.data));
    api.get('/students', { params: { size: 300 } }).then((r) => setStudents(r.data.content));
  }, [tab, tick]);

  const doPay = async () => {
    setErr('');
    try {
      const { data } = await api.post('/fees/payments', { studentFeeId: pay.fee.id, amount: Number(pay.amount), method: pay.method });
      toast('Payment recorded'); setPay(null); setReceipt(data); setTick((n) => n + 1);
    } catch (e) { setErr(errMsg(e)); }
  };
  const doAssign = async () => {
    setErr('');
    try {
      const body = { categoryId: Number(assign.categoryId), dueDate: assign.dueDate, amount: assign.amount ? Number(assign.amount) : null,
        studentId: assign.target === 'student' ? Number(assign.studentId) : null, sectionId: assign.target === 'section' ? Number(assign.sectionId) : null };
      const { data } = await api.post('/fees', body);
      toast(`Fee assigned to ${data.created} student(s)`); setAssign(null); setTick((n) => n + 1);
    } catch (e) { setErr(errMsg(e)); }
  };

  return (
    <div>
      <PageHeader title="Fees" sub="Categories, dues, payments and receipts">
        <button className="btn" onClick={() => { setErr(''); setAssign({ target: 'section', categoryId: '', dueDate: '', amount: '', sectionId: '', studentId: '' }); }}>Assign fee</button>
      </PageHeader>
      <Tabs tabs={['Dues & payments', 'Fee categories']} value={tab} onChange={setTab} />
      {tab === 'Dues & payments' ? (
        <CrudPage key={tick} embedded readOnly title="Fees" endpoint="/fees" params={{ status }} searchable={false} defaultSort={{ key: 'dueDate', dir: 'desc' }}
          toolbar={<select value={status} onChange={(e) => setStatus(e.target.value)}><option value="ALL">All</option><option value="PENDING">Unpaid / partial</option><option value="PAID">Paid</option></select>}
          columns={[{ key: 'studentName', label: 'Student', render: (f) => <div>{f.studentName}<small style={{ display: 'block', color: 'var(--muted)' }}>{f.admissionNo}</small></div> },
            { key: 'category', label: 'Category' }, { key: 'amount', label: 'Amount', render: (f) => money(f.amount) }, { key: 'paid', label: 'Paid', render: (f) => money(f.paid) },
            { key: 'balance', label: 'Balance', render: (f) => <b>{money(f.balance)}</b> }, { key: 'dueDate', label: 'Due', sortable: true, render: (f) => fmtDate(f.dueDate) },
            { key: 'status', label: 'Status', render: (f) => statusBadge(f.status) }]}
          rowActions={(f) => <>
            {f.payments.length > 0 && <button className="icon-btn" title="Latest receipt" onClick={() => api.get(`/fees/payments/${f.payments[0].id}/receipt`).then((r) => setReceipt(r.data))}><ReceiptIcon size={16} /></button>}
            {f.balance > 0 && <button className="btn sm" onClick={() => { setErr(''); setPay({ fee: f, amount: f.balance, method: 'CASH' }); }}><Wallet size={14} /> Pay</button>}</>} />
      ) : (
        <CrudPage key={tick} embedded canDelete={false} title="Fee categories" endpoint="/fees/categories" addLabel="Add category" searchable={false}
          columns={[{ key: 'name', label: 'Category' }, { key: 'description', label: 'Description' }, { key: 'defaultAmount', label: 'Default amount', render: (c) => money(c.defaultAmount) }]}
          fields={[{ name: 'name', label: 'Name', required: true }, { name: 'defaultAmount', label: 'Default amount (₹)', type: 'number', required: true }, { name: 'description', label: 'Description', type: 'textarea' }]} />
      )}

      {pay && <Modal small title="Record payment" onClose={() => setPay(null)} footer={<><button className="btn ghost" onClick={() => setPay(null)}>Cancel</button><button className="btn" onClick={doPay}>Save payment</button></>}>
        <ErrorBox>{err}</ErrorBox>
        <p style={{ marginTop: 0 }}><b>{pay.fee.studentName}</b> · {pay.fee.category}<br /><small>Balance {money(pay.fee.balance)}</small></p>
        <Field label="Amount (₹)"><input className="input" type="number" min="1" value={pay.amount} onChange={(e) => setPay({ ...pay, amount: e.target.value })} /></Field>
        <Field label="Method"><select value={pay.method} onChange={(e) => setPay({ ...pay, method: e.target.value })}>{['CASH', 'UPI', 'CARD', 'BANK'].map((m) => <option key={m}>{m}</option>)}</select></Field>
      </Modal>}
      {assign && <Modal title="Assign fee" onClose={() => setAssign(null)} footer={<><button className="btn ghost" onClick={() => setAssign(null)}>Cancel</button><button className="btn" onClick={doAssign}>Assign</button></>}>
        <ErrorBox>{err}</ErrorBox>
        <div className="form-grid">
          <Field label="Category *"><select value={assign.categoryId} onChange={(e) => setAssign({ ...assign, categoryId: e.target.value })}><option value="">— Select —</option>{cats.map((c) => <option key={c.id} value={c.id}>{c.name} ({money(c.defaultAmount)})</option>)}</select></Field>
          <Field label="Amount (blank = default)"><input className="input" type="number" value={assign.amount} onChange={(e) => setAssign({ ...assign, amount: e.target.value })} /></Field>
          <Field label="Assign to"><select value={assign.target} onChange={(e) => setAssign({ ...assign, target: e.target.value })}><option value="section">Whole section</option><option value="student">One student</option></select></Field>
          <Field label="Due date *"><input className="input" type="date" value={assign.dueDate} onChange={(e) => setAssign({ ...assign, dueDate: e.target.value })} /></Field>
          {assign.target === 'section'
            ? <Field label="Section *" className="full"><select value={assign.sectionId} onChange={(e) => setAssign({ ...assign, sectionId: e.target.value })}><option value="">— Select —</option>{sections.map((s) => <option key={s.id} value={s.id}>{s.label}</option>)}</select></Field>
            : <Field label="Student *" className="full"><select value={assign.studentId} onChange={(e) => setAssign({ ...assign, studentId: e.target.value })}><option value="">— Select —</option>{students.map((s) => <option key={s.id} value={s.id}>{s.firstName} {s.lastName} ({s.admissionNo})</option>)}</select></Field>}
        </div>
      </Modal>}
      {receipt && <ReceiptModal r={receipt} onClose={() => setReceipt(null)} />}
    </div>
  );
}
