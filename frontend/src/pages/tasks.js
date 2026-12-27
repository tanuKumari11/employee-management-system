import { useState } from 'react';
import { useAuth } from '../auth';
import Layout from '../components/Layout';
import { day, today } from '../format';
import { useLoad } from '../useLoad';

const COLUMNS = [
  { status: 'OPEN', label: 'To do' },
  { status: 'IN_PROGRESS', label: 'Doing' },
  { status: 'COMPLETED', label: 'Done' },
];
const EMPTY = { title: '', assigneeCode: '', dueDate: '', priority: 'NORMAL' };

export default function Tasks() {
  return <Layout title="Tasks"><Board /></Layout>;
}

function Board() {
  const { user, call } = useAuth();
  const isManager = user.role !== 'EMPLOYEE';
  const { data: tasks, error: loadError, reload } = useLoad('/api/tasks');
  const [over, setOver] = useState('');
  const [error, setError] = useState('');

  async function change(path, options) {
    setError('');
    try {
      await call(path, options);
      reload();
      return true;
    } catch (e) {
      setError(e.message);
      return false;
    }
  }
  const move = (id, status) => change(`/api/tasks/${id}`, { method: 'PATCH', json: { status } });

  return (
    <>
      {isManager && <NewTask onAdd={(json) => change('/api/tasks', { method: 'POST', json })} />}
      {(error || loadError) && <p className="error" role="alert">{error || loadError}</p>}
      <div className="board">
        {COLUMNS.map(({ status, label }) => {
          const list = tasks?.filter((t) => t.status === status) ?? [];
          return (
            <section key={status} className={`column ${status} ${over === status ? 'over' : ''}`}
              onDragOver={(e) => { e.preventDefault(); setOver(status); }} onDragLeave={() => setOver('')}
              onDrop={(e) => { e.preventDefault(); setOver(''); move(e.dataTransfer.getData('text/plain'), status); }}>
              <h2>{label} <span>{list.length}</span></h2>
              {list.map((t) => (
                <article key={t.id} draggable onDragStart={(e) => e.dataTransfer.setData('text/plain', String(t.id))}>
                  {t.priority === 'HIGH' && <b className="urgent">High priority</b>}
                  <h3>{t.title}</h3>
                  <p>{isManager ? `For ${t.assigneeName}` : `From ${t.assignedBy}`}</p>
                  <p className={status !== 'COMPLETED' && t.dueDate < today() ? 'late' : ''}>
                    {status !== 'COMPLETED' && t.dueDate < today() ? 'Late, was due' : 'Due'} {day(t.dueDate)}</p>
                  <div className="row">
                    {/* Dragging does not work with a keyboard or on most phones, so there is a list too */}
                    <select aria-label={`Status of ${t.title}`} value={status} onChange={(e) => move(t.id, e.target.value)}>
                      {COLUMNS.map((c) => <option key={c.status} value={c.status}>{c.label}</option>)}
                    </select>
                    {isManager && <button className="plain" onClick={() => change(`/api/tasks/${t.id}`, { method: 'DELETE' })}>Delete</button>}
                  </div>
                </article>
              ))}
              {tasks && list.length === 0 && <p className="quiet">Nothing here.</p>}
            </section>
          );
        })}
      </div>
    </>
  );
}

function NewTask({ onAdd }) {
  const [form, setForm] = useState(EMPTY);
  const [who, setWho] = useState('');
  const { data } = useLoad(`/api/employees?search=${encodeURIComponent(who)}`);
  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    if (await onAdd({ ...form, assigneeCode: who.split(' ')[0] })) {
      setForm(EMPTY);
      setWho('');
    }
  }
  return (
    <form className="panel inline" onSubmit={submit}>
      <label className="wide">New task<input required maxLength="120" value={form.title} onChange={set('title')} placeholder="What needs to be done?" /></label>
      <label>For
        <input required list="people" value={who} onChange={(e) => setWho(e.target.value)} placeholder="Name or ID" />
        <datalist id="people">{data?.employees.map((p) => <option key={p.id} value={p.code}>{p.name}</option>)}</datalist>
      </label>
      <label>Due<input required type="date" min={today()} value={form.dueDate} onChange={set('dueDate')} /></label>
      <label>Priority
        <select value={form.priority} onChange={set('priority')}><option value="LOW">Low</option><option value="NORMAL">Normal</option><option value="HIGH">High</option></select>
      </label>
      <button className="main">Add task</button>
    </form>
  );
}
