import { useEffect, useState } from 'react';
import { Download } from 'lucide-react';
import api, { errMsg } from '../../services/api';
import { PageHeader, useToast } from '../../components/ui';
import { download, monthISO } from '../../utils/format';

export default function Reports() {
  const toast = useToast();
  const [sections, setSections] = useState([]);
  const [sectionId, setSectionId] = useState('');
  const [month, setMonth] = useState(monthISO());
  useEffect(() => { api.get('/sections').then((r) => { setSections(r.data); setSectionId(r.data[0]?.id ?? ''); }); }, []);
  const get = async (type, params) => {
    try { const r = await api.get(`/reports/${type}`, { params, responseType: 'blob' }); download(r.data, `${type}-report.csv`); toast('Report downloaded'); }
    catch (e) { toast(errMsg(e) === 'Something went wrong' ? 'Could not generate report' : errMsg(e), 'error'); }
  };
  const Card = ({ title, text, children }) => <div className="card"><h3>{title}</h3><p style={{ color: 'var(--muted)', marginTop: 0 }}>{text}</p>{children}</div>;
  return (
    <div>
      <PageHeader title="Reports" sub="Download CSV files — they open directly in Excel or Google Sheets" />
      <div className="grid g2">
        <Card title="Student report" text="All active students with class, contact and parent."><button className="btn" onClick={() => get('students')}><Download size={16} /> Download</button></Card>
        <Card title="Teacher report" text="Staff list with qualification and experience."><button className="btn" onClick={() => get('teachers')}><Download size={16} /> Download</button></Card>
        <Card title="Fee report" text="Every fee with paid amount, balance and status."><button className="btn" onClick={() => get('fees')}><Download size={16} /> Download</button></Card>
        <Card title="Monthly attendance report" text="Present / absent / late / leave counts and percentage per student.">
          <div className="toolbar">
            <select value={sectionId} onChange={(e) => setSectionId(e.target.value)}>{sections.map((s) => <option key={s.id} value={s.id}>{s.label}</option>)}</select>
            <input className="input" type="month" value={month} onChange={(e) => setMonth(e.target.value)} />
            <button className="btn" disabled={!sectionId} onClick={() => get('attendance', { sectionId, month })}><Download size={16} /> Download</button>
          </div>
        </Card>
      </div>
      <p style={{ color: 'var(--muted)', marginTop: 16 }}>Tip: report cards and fee receipts have a Print / Save as PDF button on their own pages.</p>
    </div>
  );
}
