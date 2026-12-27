import { useState } from 'react';
import { useAuth } from '../auth';
import CardReader from '../components/CardReader';
import Layout from '../components/Layout';
import { day, hours, monthName, time, today } from '../format';
import { useLoad } from '../useLoad';

export default function Attendance() {
  const [month, setMonth] = useState(() => today().slice(0, 7));
  const picker = (
    <label className="month">Month
      <input type="month" value={month} max={today().slice(0, 7)} onChange={(e) => e.target.value && setMonth(e.target.value)} />
    </label>
  );
  return <Layout title="Attendance" action={picker}><Content month={month} /></Layout>;
}

function Content({ month }) {
  const { user } = useAuth();
  const { data, error, reload } = useLoad(`/api/attendance?month=${month}`);
  const own = data?.filter((a) => a.code === user.code) ?? [];
  return (
    <>
      <div className="split">
        <CardReader onTap={reload} />
        <Calendar month={month} days={own} />
      </div>
      {error && <p className="error" role="alert">{error}</p>}
      {user.role !== 'EMPLOYEE' && data && <Register month={month} records={data} />}
    </>
  );
}

/** A month of the person's own days. A filled day is a day at work. */
function Calendar({ month, days }) {
  const [year, number] = month.split('-').map(Number);
  const length = new Date(year, number, 0).getDate();
  const blanks = (new Date(year, number - 1, 1).getDay() + 6) % 7; // weeks start on Monday
  const byDate = new Map(days.map((d) => [Number(d.date.slice(8)), d]));
  return (
    <section className="panel">
      <h2>You were in on {days.length} {days.length === 1 ? 'day' : 'days'}</h2>
      <div className="calendar">
        {['M', 'T', 'W', 'T', 'F', 'S', 'S'].map((letter, i) => <b key={i} aria-hidden="true">{letter}</b>)}
        {Array.from({ length: blanks }, (_, i) => <span key={`blank${i}`} />)}
        {Array.from({ length }, (_, i) => i + 1).map((n) => {
          const d = byDate.get(n);
          return <span key={n} className={d ? 'worked' : 'day'} title={d && `${time(d.checkIn)} to ${time(d.checkOut)}`}>{n}<span className="hidden">{d ? ' present' : ''}</span></span>;
        })}
      </div>
    </section>
  );
}

const SHOWN = 60;

function Register({ month, records }) {
  const [search, setSearch] = useState('');
  const text = search.trim().toLowerCase();
  const found = records.filter((r) => `${r.name} ${r.code}`.toLowerCase().includes(text));
  return (
    <section className="panel">
      <div className="panel-head">
        <h2>Everyone in {monthName(month)}</h2>
        <input aria-label="Search a person" placeholder="Search a person" value={search} onChange={(e) => setSearch(e.target.value)} />
      </div>
      {found.length === 0 ? <p>No attendance found.</p> : (
        <table>
          <thead><tr><th>Day</th><th>Person</th><th>In</th><th>Out</th><th>Worked</th></tr></thead>
          <tbody>
            {found.slice(0, SHOWN).map((r) => (
              <tr key={r.id}>
                <td data-label="Day">{day(r.date)}</td><td data-label="Person"><b>{r.name}</b> <small>{r.code}</small></td>
                <td data-label="In">{time(r.checkIn)}</td><td data-label="Out">{time(r.checkOut)}</td><td data-label="Worked">{hours(r.minutesWorked)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      {found.length > SHOWN && <p className="quiet">Showing the newest {SHOWN} of {found.length}. Search to see less.</p>}
    </section>
  );
}
