import { render, screen } from '@testing-library/react'
import App from './App.jsx'

test('renders dashboard or login routes without crashing', () => {
  render(<App />)
  const link = screen.getByText(/SmartSpend/i)
  expect(link).toBeInTheDocument()
})
