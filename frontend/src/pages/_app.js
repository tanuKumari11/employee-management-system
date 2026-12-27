import '@fontsource-variable/schibsted-grotesk';
import '@fontsource-variable/instrument-sans';
import Head from 'next/head';
import { AuthProvider } from '../auth';
import '../styles/globals.css';

export default function App({ Component, pageProps }) {
  return (
    <AuthProvider>
      <Head>
        <title>Role Flow: attendance, tasks and pay</title>
        <meta name="viewport" content="width=device-width, initial-scale=1" />
        <meta name="description" content="An employee management system with ID card attendance, tasks and payroll." />
        <link rel="icon" type="image/svg+xml" href="/icon.svg" />
      </Head>
      <Component {...pageProps} />
    </AuthProvider>
  );
}
