import { useEffect, useState } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';

/** For a STUDENT: their own record. For a PARENT: all linked children (pick one with <ChildPicker/>). */
export default function useChildren() {
  const { user, isParent, isStudent } = useAuth();
  const [children, setChildren] = useState([]);
  const [childId, setChildId] = useState(null);
  const [loading, setLoading] = useState(true);
  useEffect(() => {
    if (isStudent && user.studentId) {
      setChildren([{ studentId: user.studentId, name: user.fullName, sectionId: user.sectionId }]);
      setChildId(user.studentId); setLoading(false);
    } else if (isParent) {
      api.get('/dashboard/parent').then((r) => { setChildren(r.data.children); setChildId(r.data.children[0]?.studentId ?? null); }).finally(() => setLoading(false));
    } else setLoading(false);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user?.id]);
  return { children, childId, setChildId, child: children.find((c) => c.studentId === childId), loading };
}
