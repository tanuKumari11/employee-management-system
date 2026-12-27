import CardReader from '../components/CardReader';
import Layout from '../components/Layout';
import { day, money } from '../format';
import { useLoad } from '../useLoad';

export default function Dashboard() {
  return <Layout title="Today"><Content /></Layout>;
}

function Content() {
  const { data, error, reload } = useLoad('/api/dashboard');
  return (
    <>
      <div className="split">
        <CardReader onTap={reload} />
        {data && (
          <dl className="mine">
            <div><dt>days present this month</dt><dd>{data.myDaysThisMonth}</dd></div>
            <div><dt>earned so far</dt><dd>{money(data.mySalarySoFar)}</dd></div>
            <div><dt>open tasks for you</dt><dd>{data.myOpenTasks}</dd></div>
          </dl>
        )}
      </div>
      {error && <p className="error" role="alert">{error}</p>}
      {data?.company && <Company company={data.company} />}
    </>
  );
}

function Company({ company }) {
  const { people, presentToday, openTasks, lastDays, departments } = company;
  const most = Math.max(people, ...lastDays.map((d) => d.people), 1);
  const biggest = Math.max(...departments.map((d) => d.people), 1);
  return (
    <>
      <section className="panel office">
        <h2>{presentToday} of {people} people came in today, and {openTasks} tasks are open</h2>
        <ul className="days">
          {lastDays.map((d) => (
            <li key={d.date} title={`${day(d.date)}: ${d.people}`}>
              <b>{d.people || ''}</b>
              <i style={{ height: `${(d.people / most) * 100}%` }} />
              <span>{new Date(`${d.date}T00:00`).getDate()}</span>
            </li>
          ))}
        </ul>
        <p className="quiet">People in the office on each of the last 14 days</p>
      </section>
      <section className="panel">
        <h2>Who works where</h2>
        <ul className="departments">
          {departments.map((d) => (
            <li key={d.name}><span>{d.name}</span><i style={{ width: `${(d.people / biggest) * 100}%` }} /><b>{d.people}</b></li>
          ))}
        </ul>
      </section>
    </>
  );
}
