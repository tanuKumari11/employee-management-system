import { useCallback, useEffect, useState } from 'react';
import { useAuth } from './auth';

/** Loads something from the API and again whenever the path changes. A slow old answer never replaces a newer one. */
export function useLoad(path) {
  const { call } = useAuth();
  const [state, setState] = useState({ data: null, error: '' });
  const [round, setRound] = useState(0);

  useEffect(() => {
    let old = false;
    call(path)
      .then((data) => { if (!old) setState({ data, error: '' }); })
      .catch((e) => { if (!old) setState((s) => ({ ...s, error: e.message })); });
    return () => { old = true; };
  }, [call, path, round]);

  return { ...state, reload: useCallback(() => setRound((n) => n + 1), []) };
}
