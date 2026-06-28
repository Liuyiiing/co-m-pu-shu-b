import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import TaskListPage from './TaskListPage'
import { clearSession } from '../state/session'

describe('TaskListPage', () => {
  const fetchMock = vi.fn()

  beforeEach(() => {
    vi.stubGlobal('fetch', fetchMock)
    clearSession()
  })

  afterEach(() => {
    vi.unstubAllGlobals()
    localStorage.clear()
  })

  it('renders task titles returned from the backend', async () => {
    fetchMock.mockResolvedValueOnce(
      new Response(
        JSON.stringify({
          code: 'SUCCESS',
          message: 'ok',
          requestId: 'req-1',
          data: {
            total: 1,
            pageNum: 1,
            pageSize: 10,
            records: [
              {
                taskId: 8,
                title: '帮取图书馆资料',
                category: '代取',
                reward: 12,
                businessStatus: 'OPEN',
                requesterNickname: '林同学',
              },
            ],
          },
        }),
        { status: 200, headers: { 'Content-Type': 'application/json' } },
      ),
    )

    render(
      <MemoryRouter>
        <TaskListPage />
      </MemoryRouter>,
    )

    expect(await screen.findByText('帮取图书馆资料')).toBeInTheDocument()
    expect(screen.getByText(/发布者：林同学/)).toBeInTheDocument()
  })

  it('shows an empty state when no tasks are returned', async () => {
    fetchMock.mockResolvedValueOnce(
      new Response(
        JSON.stringify({
          code: 'SUCCESS',
          message: 'ok',
          requestId: 'req-2',
          data: {
            total: 0,
            pageNum: 1,
            pageSize: 10,
            records: [],
          },
        }),
        { status: 200, headers: { 'Content-Type': 'application/json' } },
      ),
    )

    render(
      <MemoryRouter>
        <TaskListPage />
      </MemoryRouter>,
    )

    expect(await screen.findByText('暂无匹配任务')).toBeInTheDocument()
  })
})
