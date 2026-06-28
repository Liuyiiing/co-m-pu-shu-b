import { useEffect, useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { listTasks } from '../api/tasks'
import type { PageResponse, TaskStatus, TaskSummary } from '../api/types'
import EmptyState from '../components/EmptyState'
import LoadingView from '../components/LoadingView'
import StatusBadge from '../components/StatusBadge'
import { getSessionSnapshot } from '../state/session'

type FilterState = {
  keyword: string
  category: string
  status: TaskStatus | ''
}

const emptyFilters: FilterState = {
  keyword: '',
  category: '',
  status: '',
}

const categoryLabelMap: Record<string, string> = {
  代取: '代取',
  学习: '学习',
  跑腿: '跑腿',
  维修: '维修',
  其他: '其他',
}

export default function TaskListPage() {
  const isAdmin = getSessionSnapshot().role === 'ADMIN'
  const [draft, setDraft] = useState(emptyFilters)
  const [filters, setFilters] = useState(emptyFilters)
  const [page, setPage] = useState<PageResponse<TaskSummary> | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    listTasks({ ...filters, pageNum: 1, pageSize: 10 })
      .then((response) => {
        if (active) {
          setPage(response)
        }
      })
      .catch((caught) => {
        if (active) {
          setError(caught instanceof Error ? caught.message : '任务大厅加载失败')
        }
      })
      .finally(() => {
        if (active) {
          setLoading(false)
        }
      })

    return () => {
      active = false
    }
  }, [filters])

  function handleFilter(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setLoading(true)
    setError('')
    setFilters(draft)
  }

  const stats = useMemo(() => {
    const records = page?.records ?? []
    const openCount = records.filter((task) => task.businessStatus === 'OPEN').length
    const progressCount = records.filter((task) => task.businessStatus === 'IN_PROGRESS').length
    return {
      total: page?.total ?? 0,
      openCount,
      progressCount,
    }
  }, [page])

  return (
    <section className="page-surface marketplace-page">
      <section className="market-hero">
        <div className="market-hero-copy">
          <span className="eyebrow">校园任务大厅</span>
          <h1>更清晰地浏览校园任务，更顺畅地完成一次互助协作。</h1>
          <p>在这里查看已通过审核的任务，按关键词、分类和状态筛选，并进入完整的接单、确认、评价和通知流程。</p>
          <div className="hero-cta-row">
            {!isAdmin ? (
              <Link to="/tasks/new" className="primary-link primary-button">
                发布任务
              </Link>
            ) : (
              <Link to="/admin/tasks" className="primary-link primary-button">
                进入任务审核
              </Link>
            )}
            <a href="#task-market-grid" className="ghost-link">
              浏览任务列表
            </a>
          </div>
        </div>

        <div className="hero-insight-card">
          <span className="insight-chip">实时看板</span>
          <div className="hero-stat-grid">
            <div>
              <strong>{stats.total}</strong>
              <span>任务总数</span>
            </div>
            <div>
              <strong>{stats.openCount}</strong>
              <span>可接单任务</span>
            </div>
            <div>
              <strong>{stats.progressCount}</strong>
              <span>进行中任务</span>
            </div>
          </div>
          <p className="muted">默认展示全部类型、全部状态的已审核任务，你也可以随时用筛选器缩小范围。</p>
        </div>
      </section>

      <form className="filter-panel" onSubmit={handleFilter}>
        <div className="filter-panel-copy">
          <span className="eyebrow">快速筛选</span>
          <h2>调整任务范围</h2>
        </div>
        <div className="filter-grid">
          <label>
            关键词
            <input
              value={draft.keyword}
              onChange={(event) => setDraft((value) => ({ ...value, keyword: event.target.value }))}
              placeholder="搜索标题或描述"
            />
          </label>
          <label>
            分类
            <select value={draft.category} onChange={(event) => setDraft((value) => ({ ...value, category: event.target.value }))}>
              <option value="">全部分类</option>
              <option value="代取">代取</option>
              <option value="学习">学习</option>
              <option value="跑腿">跑腿</option>
              <option value="维修">维修</option>
              <option value="其他">其他</option>
            </select>
          </label>
          <label>
            状态
            <select
              value={draft.status}
              onChange={(event) => setDraft((value) => ({ ...value, status: event.target.value as TaskStatus | '' }))}
            >
              <option value="">全部状态</option>
              <option value="OPEN">可接单</option>
              <option value="IN_PROGRESS">进行中</option>
              <option value="PENDING_CONFIRM">待确认</option>
              <option value="COMPLETED">已完成</option>
              <option value="DISPUTED">争议中</option>
              <option value="CANCELLED">已取消</option>
            </select>
          </label>
          <button type="submit" className="primary-button filter-submit">
            应用筛选
          </button>
        </div>
      </form>

      {loading ? <LoadingView label="正在加载任务大厅" /> : null}
      {error ? <div className="notice error">{error}</div> : null}

      {!loading && !error && page?.records.length === 0 ? (
        <EmptyState
          title="暂无匹配任务"
          description="试试更换筛选条件，或者直接发布一个新的任务。"
          action={!isAdmin ? <Link to="/tasks/new">去发布任务</Link> : undefined}
        />
      ) : null}

      {!loading && !error && page && page.records.length > 0 ? (
        <section id="task-market-grid" className="task-card-grid">
          {page.records.map((task) => (
            <article className="task-card" key={task.taskId}>
              <div className="task-card-top">
                <span className="task-category-pill">{categoryLabelMap[task.category] ?? task.category}</span>
                <StatusBadge status={task.businessStatus} />
              </div>

              <div className="task-card-copy">
                <h2>{task.title}</h2>
                <p className="muted">发布者：{task.requesterNickname ?? '匿名同学'} · 适合在校园内快速协作完成。</p>
              </div>

              <div className="task-card-meta">
                <div>
                  <span>赏金</span>
                  <strong>￥{Number(task.reward).toFixed(2)}</strong>
                </div>
                <div>
                  <span>任务编号</span>
                  <strong>#{task.taskId}</strong>
                </div>
              </div>

              <div className="task-card-actions">
                <Link to={`/tasks/${task.taskId}`} className="primary-link primary-button">
                  查看详情
                </Link>
                {!isAdmin ? (
                  <Link to={`/tasks/${task.taskId}`} className="ghost-link">
                    进入接单页
                  </Link>
                ) : null}
              </div>
            </article>
          ))}
        </section>
      ) : null}
    </section>
  )
}
