import Head from 'next/head';
import Link from 'next/link';
import { useRouter } from 'next/router';
import { useEffect } from 'react';
import { useAuth } from '../auth';
import { ROLES } from '../format';

const PAGES = [
  { href: '/dashboard', label: 'Today' },
  { href: '/attendance', label: 'Attendance' },
  { href: '/tasks', label: 'Tasks' },
  { href: '/employees', label: 'People', managers: true },
  { href: '/payroll', label: 'Pay' },
];

export default function Layout({ title, action, managers, children }) {
  const { user, logout } = useAuth();
  const router = useRouter();
  const isManager = user && user.role !== 'EMPLOYEE';
  const allowed = user && (!managers || isManager);

  useEffect(() => {
    if (user === null) router.replace('/');
    else if (user && !allowed) router.replace('/dashboard');
  }, [user, allowed, router]);

  if (!allowed) return null;
  return (
    <div className={`app ${user.role}`}>
      <Head><title>{`${title} | Role Flow`}</title></Head>
      <aside>
        <Link href="/dashboard" className="logo">Role Flow</Link>
        <nav aria-label="Main">
          {PAGES.filter((p) => isManager || !p.managers).map((p) => (
            <Link key={p.href} href={p.href} aria-current={router.pathname === p.href ? 'page' : undefined}>{p.label}</Link>
          ))}
        </nav>
        <div className="me"><b>{user.name}</b><span>{ROLES[user.role]}, {user.code}</span><button onClick={logout}>Log out</button></div>
      </aside>
      <main>
        <div className="page-head"><h1>{title}</h1>{action}</div>
        {children}
      </main>
    </div>
  );
}
