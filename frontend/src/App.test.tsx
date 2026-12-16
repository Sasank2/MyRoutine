import { fireEvent, render, screen } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import App from './App';

afterEach(() => {
  vi.restoreAllMocks();
  vi.unstubAllGlobals();
});

describe('authentication', () => {
  it('shows the sign-in form and switches to registration', () => {
    render(<App />);

    expect(screen.getByRole('heading', { name: /sign in to myroutine/i })).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: /create an account/i }));
    expect(screen.getByRole('heading', { name: /create your account/i })).toBeInTheDocument();
    expect(screen.getByLabelText(/first name/i)).toBeInTheDocument();
  });

  it('toggles password visibility accessibly', () => {
    render(<App />);
    const password = screen.getByLabelText(/password/i) as HTMLInputElement;

    fireEvent.click(screen.getByRole('button', { name: 'Show' }));
    expect(password.type).toBe('text');
    expect(screen.getByRole('button', { name: 'Hide' })).toBeInTheDocument();
  });

  it('loads the signed-in dashboard from backend responses', async () => {
    const fetchMock = vi.fn(async (input: RequestInfo | URL) => {
      const url = String(input);
      const body = url.includes('/users/me')
        ? { id: 7, firstName: 'Sam', lastName: 'Lee', email: 'sam@example.com' }
        : url.includes('/dashboard')
          ? { date: '2026-12-15', caloriesConsumed: 840, waterConsumedMl: 500, pendingHabits: ['Take a walk'], completedHabits: [] }
          : { dailyCalorieTarget: 2000, dailyWaterTargetMl: 2000, dailyProteinTargetGrams: 100, timeZone: 'America/Los_Angeles' };
      return { ok: true, status: 200, json: async () => body } as Response;
    });
    vi.stubGlobal('fetch', fetchMock);
    render(<App />);
    fireEvent.change(screen.getByLabelText(/email address/i), { target: { value: 'sam@example.com' } });
    fireEvent.change(screen.getByLabelText(/password/i), { target: { value: 'long-password-123' } });
    fireEvent.click(screen.getByRole('button', { name: 'Sign in' }));

    expect(await screen.findByRole('heading', { name: /daily rhythm/i })).toBeInTheDocument();
    expect(screen.getByText('840')).toBeInTheDocument();
    expect(screen.getByText('Take a walk')).toBeInTheDocument();
    expect(fetchMock).toHaveBeenCalledWith(expect.stringContaining('/dashboard?date='), expect.any(Object));
  });
});
