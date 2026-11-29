import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';

const login = vi.fn();
vi.mock('../../context/AuthContext', () => ({ useAuth: () => ({ login, user: null }) }));
import Login from './Login';

const setup = () => render(<MemoryRouter><Login /></MemoryRouter>);

test('shows validation messages when the form is empty', async () => {
  setup();
  await userEvent.click(screen.getByRole('button', { name: /sign in/i }));
  expect(screen.getByText(/enter your username or email/i)).toBeInTheDocument();
  expect(screen.getByText(/enter your password/i)).toBeInTheDocument();
  expect(login).not.toHaveBeenCalled();
});

test('shows the server error for wrong credentials', async () => {
  login.mockRejectedValueOnce({ response: { data: { message: 'Invalid username or password' } } });
  setup();
  await userEvent.type(screen.getByLabelText(/username or email/i), 'admin');
  await userEvent.type(screen.getByLabelText(/^password/i), 'wrong');
  await userEvent.click(screen.getByRole('button', { name: /sign in/i }));
  expect(await screen.findByText('Invalid username or password')).toBeInTheDocument();
});
