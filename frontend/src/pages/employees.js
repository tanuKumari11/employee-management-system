import { useEffect, useRef, useState } from 'react';
import { useAuth } from '../auth';
import Badge from '../components/Badge';
import Layout from '../components/Layout';
import { money, ROLES } from '../format';
import { useLoad } from '../useLoad';

export default function Employees() {
  const [editing, setEditing] = useState(null); // a person, or {} for a new one
  return (
    <Layout title="People" managers action={<button className="main" onClick={() => setEditing({})}>Add a person</button>}>
      <People editing={editing} setEditing={setEditing} />
    </Layout>
  );
}

function People({ editing, setEditing }) {
  const { user } = useAuth();
  const [typed, setTyped] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const { data, error, reload } = useLoad(`/api/employees?search=${encodeURIComponent(search)}&page=${page}`);

  // Waits until the typing stops, so that not every letter asks the server
  useEffect(() => {
    const timer = setTimeout(() => { setSearch(typed); setPage(0); }, 300);
    return () => clearTimeout(timer);
  }, [typed]);

  const canEdit = (person) => user.role === 'ADMIN' || person.role === 'EMPLOYEE';
  return (
    <>
      <input className="search" aria-label="Search people" placeholder="Search by name, ID or department" maxLength="80"
        value={typed} onChange={(e) => setTyped(e.target.value)} />
      {error && <p className="error" role="alert">{error}</p>}
      {data?.total === 0 && <p>Nobody matches “{search}”.</p>}
      <div className="wall">
        {data?.employees.map((p) => (
          <Badge key={p.id} person={p}>
            <span className="salary">{money(p.monthlySalary)} a month</span>
            {canEdit(p) && <button onClick={() => setEditing(p)}>Edit</button>}
          </Badge>
        ))}
      </div>
      {data?.totalPages > 1 && (
        <div className="row">
          <button disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
          <span>Page {page + 1} of {data.totalPages}</span>
          <button disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
        </div>
      )}
      {editing && <PersonDialog key={editing.id ?? 'new'} person={editing} onClose={() => setEditing(null)}
        onSaved={(newCode) => { if (newCode) setTyped(newCode); reload(); }} />}
    </>
  );
}

function PersonDialog({ person, onClose, onSaved }) {
  const { user, call } = useAuth();
  const isNew = !person.id;
  const dialog = useRef(null);
  const [form, setForm] = useState({
    code: '', password: '', name: person.name ?? '', department: person.department ?? '',
    role: person.role ?? 'EMPLOYEE', monthlySalary: person.monthlySalary ?? '',
  });
  const [sure, setSure] = useState(false);
  const [error, setError] = useState('');
  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  useEffect(() => { dialog.current.showModal(); }, []);

  async function send(path, options) {
    setError('');
    try {
      await call(path, options);
      onSaved(isNew ? form.code : ''); // a new person may be on another page, so show their card
      onClose();
    } catch (e) {
      setError(e.message);
    }
  }
  function save(e) {
    e.preventDefault();
    const { code, password, ...rest } = form;
    const details = { ...rest, monthlySalary: Number(rest.monthlySalary) };
    if (isNew) send('/api/employees', { method: 'POST', json: { code, password, details } });
    else send(`/api/employees/${person.id}`, { method: 'PUT', json: details });
  }

  const roles = user.role === 'ADMIN' ? Object.keys(ROLES) : ['EMPLOYEE'];
  return (
    <dialog ref={dialog} onClose={onClose} aria-labelledby="dialog-title">
      <form onSubmit={save}>
        <h2 id="dialog-title">{isNew ? 'Add a person' : `Edit ${person.name}`}</h2>
        {isNew && <label>Employee ID<input required pattern="[A-Za-z]{2,5}[0-9]{1,6}" title="Letters, then numbers, like EMP009" placeholder="EMP009" value={form.code} onChange={set('code')} /></label>}
        {isNew && <label>First password, at least 8 letters<input required type="password" autoComplete="new-password" minLength="8" maxLength="72" value={form.password} onChange={set('password')} /></label>}
        <label>Name<input required maxLength="80" value={form.name} onChange={set('name')} /></label>
        <label>Department<input required maxLength="50" value={form.department} onChange={set('department')} /></label>
        <label>Role<select value={form.role} onChange={set('role')}>{roles.map((r) => <option key={r} value={r}>{ROLES[r]}</option>)}</select></label>
        <label>Monthly salary in rupees<input required type="number" min="0" max="99999999" step="0.01" value={form.monthlySalary} onChange={set('monthlySalary')} /></label>
        {error && <p className="error" role="alert">{error}</p>}
        <div className="row">
          <button className="main">Save</button>
          <button type="button" onClick={() => dialog.current.close()}>Cancel</button>
          {!isNew && person.code !== user.code && (
            <button type="button" className="danger" onClick={() => (sure ? send(`/api/employees/${person.id}`, { method: 'DELETE' }) : setSure(true))}>
              {sure ? 'Yes, remove' : 'Remove'}
            </button>
          )}
        </div>
      </form>
    </dialog>
  );
}
