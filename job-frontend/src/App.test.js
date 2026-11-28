import { render, screen } from '@testing-library/react';
import App from './App';

test('redirects the root route to the login page', () => {
  render(<App />);
  expect(screen.getByRole('heading', { name: /login/i })).toBeInTheDocument();
});
