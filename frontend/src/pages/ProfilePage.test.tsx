import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import ProfilePage from './ProfilePage'
import { clearSession, saveSession } from '../state/session'

describe('ProfilePage', () => {
  const fetchMock = vi.fn()

  beforeEach(() => {
    vi.stubGlobal('fetch', fetchMock)
    clearSession()
    saveSession({
      accessToken: 'access-token',
      refreshToken: 'refresh-token',
      userId: 7,
    })
  })

  afterEach(() => {
    vi.unstubAllGlobals()
    localStorage.clear()
  })

  it('renders profile statistics returned from the backend', async () => {
    fetchMock
      .mockResolvedValueOnce(
        new Response(
          JSON.stringify({
            code: 'SUCCESS',
            message: 'ok',
            requestId: 'req-profile-1',
            data: {
              userId: 7,
              studentNo: '20240007',
              nickname: '李同学',
              college: '计算机学院',
              role: 'USER',
              campusVerified: true,
              creditScore: 108,
              phoneMasked: '138****0000',
              completedTaskCount: 6,
              positiveReviewCount: 5,
              negativeReviewCount: 1,
            },
          }),
          { status: 200, headers: { 'Content-Type': 'application/json' } },
        ),
      )
      .mockResolvedValueOnce(
        new Response(
          JSON.stringify({
            code: 'SUCCESS',
            message: 'ok',
            requestId: 'req-profile-2',
            data: [],
          }),
          { status: 200, headers: { 'Content-Type': 'application/json' } },
        ),
      )

    render(
      <MemoryRouter>
        <ProfilePage />
      </MemoryRouter>,
    )

    expect(await screen.findByRole('heading', { name: '李同学' })).toBeInTheDocument()
    expect(screen.getByText('20240007')).toBeInTheDocument()
    expect(screen.getByText('108')).toBeInTheDocument()
    expect(screen.getByText('6')).toBeInTheDocument()
    expect(screen.getByText('5')).toBeInTheDocument()
    expect(screen.getByText('1')).toBeInTheDocument()
    expect(screen.getByText('138****0000')).toBeInTheDocument()
  })
})
