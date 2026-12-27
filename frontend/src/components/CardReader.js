import { useState } from 'react';
import { useAuth } from '../auth';
import { time } from '../format';
import { useLoad } from '../useLoad';

/** The card reader at the office door. The first tap checks in, the second one checks out. */
export default function CardReader({ onTap }) {
  const { call, user } = useAuth();
  const { data: today, error: loadError, reload } = useLoad('/api/attendance/today');
  const [tapping, setTapping] = useState(false);
  const [error, setError] = useState('');

  async function tap() {
    setTapping(true);
    setError('');
    try {
      await call('/api/attendance/tap', { method: 'POST' });
      reload();
      onTap?.();
    } catch (e) {
      setError(e.message);
    } finally {
      setTimeout(() => setTapping(false), 500); // lets the card finish its movement
    }
  }

  const state = !today ? 'Loading…' : today.checkOut ? 'Done for today' : today.checkIn ? 'You are in' : 'Not in yet';
  const button = today?.checkIn ? 'Tap to check out' : 'Tap to check in';
  return (
    <section className={`reader ${today?.checkIn && !today.checkOut ? 'in' : ''} ${tapping ? 'tapping' : ''}`}>
      <div className="device" aria-hidden="true">
        <i className="light" /><i className="wave" /><i className="wave" />
        <div className={`mini-card ${user.role}`}>{user.code}</div>
      </div>
      <div>
        <h2>{state}</h2>
        <p>In {time(today?.checkIn)}, out {time(today?.checkOut)}</p>
        <button className="main" onClick={tap} disabled={tapping || !today || Boolean(today.checkOut)}>{button}</button>
        {(error || loadError) && <p className="error" role="alert">{error || loadError}</p>}
      </div>
    </section>
  );
}
