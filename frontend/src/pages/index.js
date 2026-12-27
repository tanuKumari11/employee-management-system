import { useRouter } from 'next/router';
import { useEffect, useState } from 'react';
import { api, wakeServer } from '../api';
import { useAuth } from '../auth';
import Badge from '../components/Badge';

const CARDS = [
  { role: 'EMPLOYEE', name: 'Rohit Gupta', department: 'Development', code: 'EMP001', can: 'Tap in, move tasks, get payslips' },
  { role: 'ADMIN', name: 'Rahul Sharma', department: 'Management', code: 'AD001', can: 'Manage everyone and everything' },
  { role: 'HR', name: 'Kavita Rao', department: 'Human Resources', code: 'HR001', can: 'Manage employees and run payroll' },
];

export default function Login() {
  const { user, enter } = useAuth();
  const router = useRouter();
  const [awake, setAwake] = useState(false);
  const [entering, setEntering] = useState('');
  const [form, setForm] = useState({ code: '', password: '' });
  const [error, setError] = useState('');

  useEffect(() => {
    wakeServer().then(() => setAwake(true)).catch((e) => setError(e.message));
  }, []);
  useEffect(() => { if (user) router.replace('/dashboard'); }, [user, router]);

  async function login(path, json, label) {
    setEntering(label);
    setError('');
    try {
      await wakeServer(); // answers at once when the server is already awake
      enter(await api(path, { method: 'POST', json }));
    } catch (e) {
      setError(e.message);
      setEntering('');
    }
  }

  return (
    <main className="door">
      <header>
        <b className="logo">Role Flow</b>
        <span className={`server ${awake ? 'on' : ''}`} role="status">{awake ? 'Office is open' : 'Opening the office, up to 3 minutes'}</span>
      </header>
      <h1>Pick your card to walk in</h1>
      <p>One office, three roles. Each card opens different doors.</p>
      <div className="cards">
        {CARDS.map((card) => (
          <button key={card.role} className="card-button" disabled={Boolean(entering)}
            onClick={() => login('/api/auth/demo', { role: card.role }, card.role)}>
            <Badge person={card} hanging />
            <span className="can">{entering === card.role ? 'Opening the door…' : card.can}</span>
          </button>
        ))}
      </div>
      {error && <p className="error" role="alert">{error}</p>}
      <details>
        <summary>I have my own employee ID</summary>
        <form onSubmit={(e) => { e.preventDefault(); login('/api/auth/login', form, 'form'); }}>
          <label>Employee ID
            <input required maxLength="20" autoComplete="username" value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value })} />
          </label>
          <label>Password
            <input required type="password" maxLength="72" autoComplete="current-password" value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })} />
          </label>
          <button disabled={Boolean(entering)}>Log in</button>
        </form>
      </details>
      <footer>Made by Tanu Kumari with Java, Spring Boot, MySQL and Next.js. The people are made up, and demo data is reset often.
        {' '}<a href="https://github.com/tanuKumari11/employee-management-system" target="_blank" rel="noreferrer">Code on GitHub</a></footer>
    </main>
  );
}
