import { useState } from 'react';
import { download, saveFile } from '../api';
import { useAuth } from '../auth';
import Layout from '../components/Layout';
import { money, monthName, today } from '../format';
import { useLoad } from '../useLoad';

export default function Payroll() {
  const { user } = useAuth();
  return <Layout title="Pay">{user && (user.role === 'EMPLOYEE' ? <MySlips /> : <Office />)}</Layout>;
}

function useDownload() {
  const { token } = useAuth();
  const [error, setError] = useState('');
  const get = (slip) => {
    setError('');
    download(`/api/payslips/${slip.id}/pdf`, token, `payslip-${slip.code}-${slip.month}.pdf`).catch((e) => setError(e.message));
  };
  return [get, error];
}

function MySlips() {
  const { data, error } = useLoad('/api/payslips');
  const [get, downloadError] = useDownload();
  return (
    <>
      {(error || downloadError) && <p className="error" role="alert">{error || downloadError}</p>}
      {data?.length === 0 && <p>No payslips yet. HR makes them at the end of the month.</p>}
      <div className="slips">
        {data?.map((s) => (
          <article key={s.id} className="slip">
            <h2>{monthName(s.month)}</h2>
            <strong>{money(s.netSalary)}</strong>
            <dl>
              <div><dt>Monthly salary</dt><dd>{money(s.monthlySalary)}</dd></div>
              <div><dt>Days present</dt><dd>{s.daysPresent} of 30</dd></div>
            </dl>
            <button className="main" onClick={() => get(s)}>Download PDF</button>
          </article>
        ))}
      </div>
    </>
  );
}

function Office() {
  const { call } = useAuth();
  const [month, setMonth] = useState(() => today().slice(0, 7));
  const { data, error: loadError, reload } = useLoad(`/api/payroll/${month}`);
  const [get, downloadError] = useDownload();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function run() {
    setBusy(true);
    setError('');
    try {
      await call(`/api/payroll/${month}`, { method: 'POST' });
      reload();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  function exportCsv() {
    const cell = (value) => {
      // Text that starts with = + - @ would run as a formula in Excel
      const text = typeof value === 'string' && /^[=+\-@]/.test(value) ? `'${value}` : String(value);
      return `"${text.replaceAll('"', '""')}"`;
    };
    const rows = [['ID', 'Name', 'Department', 'Monthly salary', 'Days present', 'Net salary'],
      ...data.map((s) => [s.code, s.name, s.department, s.monthlySalary, s.daysPresent, s.netSalary])];
    saveFile(new Blob(['\uFEFF' + rows.map((r) => r.map(cell).join(',')).join('\n')], { type: 'text/csv' }), `payroll-${month}.csv`);
  }

  const total = data?.reduce((sum, s) => sum + s.netSalary, 0) ?? 0;
  const message = error || loadError || downloadError;
  return (
    <>
      <section className="payday">
        <label>Month<input type="month" value={month} max={today().slice(0, 7)} onChange={(e) => e.target.value && setMonth(e.target.value)} /></label>
        <div><span>{data?.length ? `To pay ${data.length} people` : 'Not calculated yet'}</span><strong>{money(total)}</strong></div>
        <button className="main" onClick={run} disabled={busy}>{busy ? 'Calculating…' : data?.length ? 'Calculate again' : 'Run payroll'}</button>
      </section>
      <p className="quiet">Net salary is the monthly salary divided by 30, times the days present. Running it again corrects the slips and never pays twice.</p>
      {message && <p className="error" role="alert">{message}</p>}
      {data?.length > 0 && (
        <section className="panel">
          <div className="panel-head"><h2>{monthName(month)}</h2><button onClick={exportCsv}>Export for Excel</button></div>
          <table>
            <thead><tr><th>Person</th><th>Department</th><th>Days</th><th>Monthly</th><th>Net salary</th><th>Payslip</th></tr></thead>
            <tbody>
              {data.map((s) => (
                <tr key={s.id}>
                  <td data-label="Person"><b>{s.name}</b> <small>{s.code}</small></td><td data-label="Department">{s.department}</td>
                  <td data-label="Days">{s.daysPresent}</td><td data-label="Monthly">{money(s.monthlySalary)}</td>
                  <td data-label="Net salary"><b>{money(s.netSalary)}</b></td>
                  <td data-label="Payslip"><button aria-label={`Payslip of ${s.name}`} onClick={() => get(s)}>PDF</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
    </>
  );
}
