import { useCallback, useEffect, useState } from 'react';
import { ArrowDown, ArrowUp, Pencil, Plus, Search, Trash2 } from 'lucide-react';
import api, { errMsg } from '../services/api';
import { Confirm, Empty, ErrorBox, Field, Loading, Modal, PageHeader, Pager, useToast } from './ui';

/**
 * One reusable page for list + search + sort + pagination + add/edit modal + delete confirm.
 * Works with Spring "Page" responses (server-side paging) and with plain arrays (client-side paging).
 */
export default function CrudPage({
  title, subtitle, endpoint, columns, fields, params = {}, toolbar, embedded = false,
  readOnly = false, canEdit = true, canDelete = true, addLabel = 'Add new', rowActions,
  toForm, toPayload, defaultSort, pageSize = 10, searchable = true, deleteMessage = 'This record will be removed.',
}) {
  const toast = useToast();
  const [raw, setRaw] = useState([]);
  const [paged, setPaged] = useState(false);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(0);
  const [qInput, setQInput] = useState('');
  const [q, setQ] = useState('');
  const [sort, setSort] = useState(defaultSort || null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [editing, setEditing] = useState(null);
  const [deleting, setDeleting] = useState(null);
  const paramKey = JSON.stringify(params);

  useEffect(() => { const t = setTimeout(() => setQ(qInput.trim()), 350); return () => clearTimeout(t); }, [qInput]);
  useEffect(() => { setPage(0); }, [q, paramKey]);

  const load = useCallback(async () => {
    setLoading(true); setError('');
    try {
      const query = { ...params, size: pageSize, page };
      if (q) query.q = q;
      if (sort) query.sort = `${sort.key},${sort.dir}`;
      const { data } = await api.get(endpoint, { params: query });
      if (Array.isArray(data)) { setPaged(false); setRaw(data); }
      else { setPaged(true); setRaw(data.content); setTotal(data.totalElements); }
    } catch (e) { setError(errMsg(e)); } finally { setLoading(false); }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [endpoint, paramKey, page, q, sort, pageSize]);
  useEffect(() => { load(); }, [load]);

  let rows = raw, count = total;
  if (!paged) {
    if (q) rows = rows.filter((r) => JSON.stringify(Object.values(r)).toLowerCase().includes(q.toLowerCase()));
    if (sort) rows = [...rows].sort((a, b) => ((a[sort.key] ?? '') > (b[sort.key] ?? '') ? 1 : -1) * (sort.dir === 'asc' ? 1 : -1));
    count = rows.length;
    rows = rows.slice(page * pageSize, (page + 1) * pageSize);
  }
  const toggleSort = (key) => setSort((s) => (s?.key === key ? { key, dir: s.dir === 'asc' ? 'desc' : 'asc' } : { key, dir: 'asc' }));

  return (
    <div>
      {!embedded && <PageHeader title={title} sub={subtitle}>
        {!readOnly && fields && <button className="btn" onClick={() => setEditing({})}><Plus size={16} /> {addLabel}</button>}
      </PageHeader>}
      <div className="toolbar">
        {searchable && <div className="search"><Search size={16} /><input className="input" placeholder="Search…" value={qInput} onChange={(e) => setQInput(e.target.value)} aria-label="Search" /></div>}
        {toolbar}
        {embedded && !readOnly && fields && <button className="btn" onClick={() => setEditing({})}><Plus size={16} /> {addLabel}</button>}
      </div>
      <ErrorBox>{error}</ErrorBox>
      {loading && !raw.length ? <Loading /> : (
        <div className="table-wrap">
          <table>
            <thead><tr>
              {columns.map((c) => (
                <th key={c.key} className={c.sortable ? 'sortable' : ''} onClick={() => c.sortable && toggleSort(c.key)}>
                  {c.label} {sort?.key === c.key && (sort.dir === 'asc' ? <ArrowUp size={12} /> : <ArrowDown size={12} />)}
                </th>))}
              {(rowActions || (!readOnly && (canEdit || canDelete))) && <th />}
            </tr></thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.id}>
                  {columns.map((c) => <td key={c.key}>{c.render ? c.render(r) : (r[c.key] ?? '—')}</td>)}
                  {(rowActions || (!readOnly && (canEdit || canDelete))) && (
                    <td className="actions">
                      {rowActions?.(r, load)}
                      {!readOnly && canEdit && fields && <button className="icon-btn" title="Edit" onClick={() => setEditing(toForm ? toForm(r) : r)}><Pencil size={16} /></button>}
                      {!readOnly && canDelete && <button className="icon-btn del" title="Delete" onClick={() => setDeleting(r)}><Trash2 size={16} /></button>}
                    </td>)}
                </tr>))}
            </tbody>
          </table>
          {!rows.length && <Empty text={q ? 'No matching records' : 'No records yet'} />}
        </div>)}
      <Pager page={page} size={pageSize} total={count} onPage={setPage} />

      {editing && <FormModal title={`${editing.id ? 'Edit' : 'Add'} ${title?.replace(/s$/, '') ?? 'record'}`} fields={fields} initial={editing}
        onClose={() => setEditing(null)}
        onSubmit={async (values) => {
          const payload = toPayload ? toPayload(values) : values;
          if (editing.id) await api.put(`${endpoint}/${editing.id}`, payload); else await api.post(endpoint, payload);
          toast(editing.id ? 'Changes saved' : 'Created successfully'); setEditing(null); load();
        }} />}
      {deleting && <Confirm message={deleteMessage} onCancel={() => setDeleting(null)} onConfirm={async () => {
        try { await api.delete(`${endpoint}/${deleting.id}`); toast('Deleted'); setDeleting(null); load(); }
        catch (e) { toast(errMsg(e), 'error'); setDeleting(null); }
      }} />}
    </div>
  );
}

/** Generic form modal driven by a fields array: {name,label,type,required,options,full,placeholder} */
export function FormModal({ title, fields, initial, onClose, onSubmit }) {
  const [v, setV] = useState(() => Object.fromEntries(fields.map((f) => [f.name, initial[f.name] ?? (f.type === 'multiselect' ? [] : '')])));
  const [errors, setErrors] = useState({});
  const [busy, setBusy] = useState(false);
  const [serverErr, setServerErr] = useState('');
  const set = (n, val) => setV((s) => ({ ...s, [n]: val }));

  const submit = async (e) => {
    e.preventDefault();
    const errs = {};
    fields.forEach((f) => {
      const val = v[f.name];
      if (f.required && (val === '' || val == null || (Array.isArray(val) && !val.length))) errs[f.name] = `${f.label} is required`;
      else if (f.type === 'email' && val && !/^\S+@\S+\.\S+$/.test(val)) errs[f.name] = 'Enter a valid email';
      else if (f.minLength && val && val.length < f.minLength) errs[f.name] = `At least ${f.minLength} characters`;
    });
    setErrors(errs);
    if (Object.keys(errs).length) return;
    const payload = {};
    fields.forEach((f) => {
      const val = v[f.name];
      payload[f.name] = f.type === 'number' ? (val === '' ? null : Number(val))
        : f.type === 'select' && f.numeric ? (val === '' ? null : Number(val))
        : f.type === 'multiselect' ? val.map(Number)
        : f.type === 'checkbox' ? !!val
        : val === '' ? null : val;
    });
    setBusy(true); setServerErr('');
    try { await onSubmit(payload); } catch (err) { setServerErr(errMsg(err)); } finally { setBusy(false); }
  };

  return (
    <Modal title={title} onClose={onClose} footer={<>
      <button type="button" className="btn ghost" onClick={onClose}>Cancel</button>
      <button form="crud-form" className="btn" disabled={busy}>{busy ? 'Saving…' : 'Save'}</button></>}>
      <form id="crud-form" onSubmit={submit} noValidate>
        <ErrorBox>{serverErr}</ErrorBox>
        <div className="form-grid">
          {fields.map((f) => (
            <Field key={f.name} label={f.label + (f.required ? ' *' : '')} error={errors[f.name]} className={f.full || f.type === 'textarea' ? 'full' : ''}>
              {f.type === 'select' ? (
                <select value={v[f.name]} onChange={(e) => set(f.name, e.target.value)}>
                  <option value="">— Select —</option>
                  {(f.options || []).map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
                </select>
              ) : f.type === 'multiselect' ? (
                <select multiple size={4} value={v[f.name].map(String)} onChange={(e) => set(f.name, [...e.target.selectedOptions].map((o) => o.value))}>
                  {(f.options || []).map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
                </select>
              ) : f.type === 'textarea' ? (
                <textarea rows={3} value={v[f.name]} onChange={(e) => set(f.name, e.target.value)} />
              ) : f.type === 'checkbox' ? (
                <label style={{ display: 'flex', gap: 8, alignItems: 'center', fontWeight: 500 }}><input type="checkbox" checked={!!v[f.name]} onChange={(e) => set(f.name, e.target.checked)} /> {f.hint || 'Yes'}</label>
              ) : (
                <input className={`input ${errors[f.name] ? 'bad' : ''}`} type={f.type || 'text'} step={f.step} value={v[f.name]} placeholder={f.placeholder}
                  onChange={(e) => set(f.name, e.target.value)} autoComplete="off" />
              )}
            </Field>))}
        </div>
      </form>
    </Modal>
  );
}
