import { defineConfig } from '@playwright/test';

// Needs the backend on port 8080 and a finished `npm run build`
export default defineConfig({
  testDir: 'e2e',
  use: { baseURL: 'http://localhost:3000', timezoneId: 'Asia/Kolkata', screenshot: 'only-on-failure' },
  webServer: { command: 'npx --yes serve@14 out -l 3000', url: 'http://localhost:3000', reuseExistingServer: true },
});
