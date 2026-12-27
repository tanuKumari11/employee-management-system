import { readFile } from 'node:fs/promises';
import { expect, test } from '@playwright/test';

/** The real website with the real backend and its sample data. */
async function enterAs(page, name) {
  await page.goto('/');
  await page.getByRole('button', { name }).click();
  await expect(page.getByRole('heading', { name: 'Today', exact: true })).toBeVisible();
}

test('an employee taps in, moves a task and downloads a payslip', async ({ page }) => {
  await enterAs(page, 'Rohit Gupta');
  await expect(page.getByRole('link', { name: 'People' })).toHaveCount(0);
  await page.getByRole('button', { name: 'Tap to check in' }).click();
  await expect(page.getByRole('heading', { name: 'You are in' })).toBeVisible();
  await expect(page.getByText(/In \d+:\d\d [ap]m, out –/)).toBeVisible();

  await page.getByRole('link', { name: 'Tasks' }).click();
  await page.getByLabel('Status of Write tests for the invoice module').selectOption('COMPLETED');
  await expect(page.locator('.column').nth(2)).toContainText('Write tests for the invoice module');

  await page.getByRole('link', { name: 'Pay', exact: true }).click();
  const download = page.waitForEvent('download');
  await page.getByRole('button', { name: 'Download PDF' }).first().click();
  expect((await readFile(await (await download).path())).subarray(0, 5).toString()).toBe('%PDF-');
});

test('HR adds a person, gives them a task, runs payroll and removes them', async ({ page }) => {
  await enterAs(page, 'Kavita Rao');
  await page.getByRole('link', { name: 'People' }).click();
  await page.getByRole('button', { name: 'Add a person' }).click();
  const dialog = page.getByRole('dialog');
  await dialog.getByLabel('Employee ID').fill('EMP777');
  await dialog.getByLabel('First password').fill('a-long-password');
  await dialog.getByLabel('Name').fill('Meera Das');
  await dialog.getByLabel('Department').fill('Support');
  await dialog.getByLabel('Monthly salary').fill('25000');
  await dialog.getByRole('button', { name: 'Save' }).click();
  const card = page.locator('.badge', { hasText: 'EMP777' });
  await expect(card).toContainText('₹25,000');

  await page.getByRole('link', { name: 'Tasks' }).click();
  await page.getByLabel('New task').fill('Meet the team');
  await page.getByLabel('For', { exact: true }).fill('EMP777');
  await page.getByLabel('Due').fill('2099-01-05');
  await page.getByRole('button', { name: 'Add task' }).click();
  await expect(page.locator('article', { hasText: 'Meet the team' })).toContainText('For Meera Das');

  await page.getByRole('link', { name: 'Pay', exact: true }).click();
  await page.getByRole('button', { name: 'Run payroll' }).click();
  await expect(page.locator('tbody tr', { hasText: 'Meera Das' })).toContainText('₹25,000');

  await page.getByRole('link', { name: 'Attendance' }).click();
  await expect(page.getByRole('heading', { name: /^Everyone in/ })).toBeVisible();

  await page.getByRole('link', { name: 'People' }).click();
  await page.getByLabel('Search people').fill('EMP777');
  await expect(page.locator('.badge')).toHaveCount(1);
  await card.getByRole('button', { name: 'Edit' }).click();
  await page.getByRole('button', { name: 'Remove' }).click();
  await page.getByRole('button', { name: 'Yes, remove' }).click();
  await expect(page.getByText('Nobody matches')).toBeVisible();
});
