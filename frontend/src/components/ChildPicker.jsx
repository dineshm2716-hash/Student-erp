export default function ChildPicker({ kids, value, onChange }) {
  if (!kids || kids.length < 2) return null;
  return (
    <div className="kids" role="tablist" aria-label="Choose child">
      {kids.map((k) => <button key={k.studentId} className={value === k.studentId ? 'on' : ''} onClick={() => onChange(k.studentId)}>{k.name}</button>)}
    </div>
  );
}
