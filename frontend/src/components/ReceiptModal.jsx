import { Printer } from 'lucide-react';
import { Modal } from './ui';
import { fmtDate, money } from '../utils/format';

/** Print-friendly receipt: use the browser's Print dialog → "Save as PDF". */
export default function ReceiptModal({ r, onClose }) {
  return (
    <Modal title="Fee receipt" onClose={onClose} footer={<><button className="btn ghost" onClick={onClose}>Close</button><button className="btn" onClick={() => window.print()}><Printer size={16} /> Print / PDF</button></>}>
      <div className="printable print-doc">
        <h2>ChalkLine School</h2><small>Fee receipt · {r.receiptNo}</small>
        <table style={{ marginTop: 14 }}><tbody>
          {[['Student', `${r.studentName} (${r.admissionNo})`], ['Class', r.sectionName], ['Fee', r.category], ['Amount paid', money(r.amount)], ['Date', fmtDate(r.paidOn)], ['Method', r.method],
            ['Balance after payment', money(r.balanceAfter)], ['Received by', r.receivedBy || '—']].map(([k, v]) => <tr key={k}><th>{k}</th><td>{v}</td></tr>)}
        </tbody></table>
      </div>
    </Modal>
  );
}
