import { useState } from 'react';
import { Receipt } from 'lucide-react';
import useFetch from '../../hooks/useFetch';
import useChildren from '../../hooks/useChildren';
import ChildPicker from '../../components/ChildPicker';
import ReceiptModal from '../../components/ReceiptModal';
import { statusBadge } from '../admin/Fees';
import api from '../../services/api';
import { Empty, ErrorBox, Loading, PageHeader, StatCard } from '../../components/ui';
import { fmtDate, money } from '../../utils/format';

export default function MyFees() {
  const { children, childId, setChildId, loading: lc } = useChildren();
  const { data: fees, loading, error } = useFetch(childId ? `/fees/student/${childId}` : null);
  const [receipt, setReceipt] = useState(null);
  if (lc || loading) return <Loading />;
  if (!childId) return <Empty text="No student record is linked to your account" />;
  const sum = (k) => (fees || []).reduce((n, f) => n + Number(f[k]), 0);
  return (
    <div>
      <PageHeader title="Fees" sub="What is due, what is paid, and receipts" />
      <ChildPicker kids={children} value={childId} onChange={setChildId} />
      <ErrorBox>{error}</ErrorBox>
      <div className="stats"><StatCard label="Total fees" value={money(sum('amount'))} /><StatCard label="Paid" value={money(sum('paid'))} tone="var(--ok)" /><StatCard label="Balance due" value={money(sum('balance'))} tone="var(--bad)" /></div>
      <div className="table-wrap"><table><thead><tr><th>Fee</th><th>Amount</th><th>Paid</th><th>Balance</th><th>Due</th><th>Status</th><th>Receipts</th></tr></thead><tbody>
        {(fees || []).map((f) => <tr key={f.id}><td>{f.category}</td><td>{money(f.amount)}</td><td>{money(f.paid)}</td><td><b>{money(f.balance)}</b></td><td>{fmtDate(f.dueDate)}</td><td>{statusBadge(f.status)}</td>
          <td>{f.payments.map((p) => <button key={p.id} className="icon-btn" title={p.receiptNo} onClick={() => api.get(`/fees/payments/${p.id}/receipt`).then((r) => setReceipt(r.data))}><Receipt size={16} /></button>)}</td></tr>)}</tbody></table>
        {!fees?.length && <Empty text="No fees assigned" />}</div>
      {receipt && <ReceiptModal r={receipt} onClose={() => setReceipt(null)} />}
    </div>
  );
}
