import { useCallback, useEffect, useState } from 'react';
import api, { errMsg } from '../services/api';

/** const { data, loading, error, reload } = useFetch('/students/1') */
export default function useFetch(url, params) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(!!url);
  const [error, setError] = useState('');
  const key = JSON.stringify(params ?? {});
  const load = useCallback(async () => {
    if (!url) { setData(null); setLoading(false); return; }
    setLoading(true); setError('');
    try { setData((await api.get(url, { params })).data); }
    catch (e) { setError(errMsg(e)); }
    finally { setLoading(false); }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [url, key]);
  useEffect(() => { load(); }, [load]);
  return { data, loading, error, reload: load };
}
