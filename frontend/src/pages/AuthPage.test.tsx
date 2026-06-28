import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import AuthPage from './AuthPage'
import { clearSession, getSessionSnapshot } from '../state/session'

describe('AuthPage', () => {
  const fetchMock = vi.fn()

  beforeEach(() => {
    vi.stubGlobal('fetch', fetchMock)
    clearSession()
  })

  afterEach(() => {
    vi.unstubAllGlobals()
    localStorage.clear()
  })

  it('submits login to the backend, saves session, and navigates to tasks', async () => {
    fetchMock.mockResolvedValueOnce(
      new Response(
        JSON.stringify({
          code: 'SUCCESS',
          message: 'ok',
          requestId: 'req-1',
          data: {
            userId: 12,
            accessToken: 'access-token',
            expiresIn: 3600,
            refreshToken: 'refresh-token',
            refreshExpiresIn: 604800,
          },
        }),
        { status: 200, headers: { 'Content-Type': 'application/json' } },
      ),
    )

    render(
      <MemoryRouter initialEntries={['/login']}>
        <Routes>
          <Route path="/login" element={<AuthPage />} />
          <Route path="/tasks" element={<h1>任务大厅</h1>} />
        </Routes>
      </MemoryRouter>,
    )

    await userEvent.type(screen.getByLabelText('学号'), '20240001')
    await userEvent.type(screen.getByLabelText('密码'), 'Password1')
    await userEvent.click(screen.getAllByRole('button', { name: '登录' })[1])

    await waitFor(() => {
      expect(fetchMock).toHaveBeenCalledWith(
        '/api/auth/login',
        expect.objectContaining({
          method: 'POST',
          body: JSON.stringify({ studentNo: '20240001', password: 'Password1', role: 'USER' }),
        }),
      )
    })

    expect(getSessionSnapshot()).toMatchObject({
      accessToken: 'access-token',
      refreshToken: 'refresh-token',
      userId: 12,
    })
    expect(await screen.findByRole('heading', { name: '任务大厅' })).toBeInTheDocument()
  })
})
