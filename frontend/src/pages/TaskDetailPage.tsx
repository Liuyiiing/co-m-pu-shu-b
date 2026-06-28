import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { acceptTask, getTask } from '../api/tasks'
import type { TaskDetail } from '../api/types'
import LoadingView from '../components/LoadingView'
import ReportForm from '../components/ReportForm'
import StatusBadge from '../components/StatusBadge'
import { getAccessToken, getSessionSnapshot } from '../state/session'
import { auditStatusLabels } from '../utils/labels'
import { statusLabels } from '../utils/status-labels'

const categoryLabelMap: Record<string, string> = {
  代取: '代取',
  学习: '学习',
  跑腿: '跑腿',
  维修: '维修',
  其他: '其他',
}

export default function TaskDetailPage() {
  const { taskId } = useParams()
  const navigate = useNavigate()
  const location = useLocation()
  const isAdmin = getSessionSnapshot().role === 'ADMIN'
  const [task, setTask] = useState<TaskDetail | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [actionError, setActionError] = useState('')

  useEffect(() => {
    if (!taskId) {
      return
    }

    let active = true
    getTask(taskId)
      .then((response) => {
        if (active) {
          setTask(response)
        }
      })
      .catch((caught) => {
        if (active) {
          setError(caught instanceof Error ? caught.message : '任务详情加载失败')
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
  }, [taskId])

  async function handleAccept() {
    if (!taskId || isAdmin) {
      return
    }

    setActionError('')
    if (!getAccessToken()) {
      navigate('/login', { state: { from: location.pathname } })
      return
    }

    try {
      const response = await acceptTask(taskId)
      navigate(`/orders/${response.orderId}`)
    } catch (caught) {
      setActionError(caught instanceof Error ? caught.message : '接单失败')
    }
  }

  if (loading) {
    return <LoadingView label="正在加载任务详情" />
  }

  if (error || !task) {
    return (
      <section className="page-surface">
        <div className="notice error">{error || '任务不存在'}</div>
        <Link to="/tasks">返回任务大厅</Link>
      </section>
    )
  }

  const canAccept = task.businessStatus === 'OPEN' && !isAdmin

  return (
    <section className="page-surface">
      <div className="detail-hero">
        <div className="detail-hero-copy">
          <div className="detail-topline">
            <span className="task-category-pill">{categoryLabelMap[task.category] ?? task.category}</span>
            <StatusBadge status={task.businessStatus} />
          </div>
          <span className="eyebrow">任务详情 #{task.taskId}</span>
          <h1>{task.title}</h1>
          <p className="lead-text">在这里查看任务说明、时间地点和审核状态，并决定是否进入接单与协作流程。</p>
        </div>

        <aside className="detail-price-card">
          <span className="muted">赏金</span>
          <strong>￥{Number(task.reward).toFixed(2)}</strong>
          <p>{canAccept ? '该任务当前可接单，确认后会进入订单协作流程。' : '该任务当前暂不可接单。'}</p>
          {canAccept ? (
            <button type="button" className="primary-button full-width" onClick={handleAccept}>
              接下这个任务
            </button>
          ) : (
            <button type="button" className="primary-button full-width" disabled>
              {isAdmin ? '管理员不能接单' : '当前不可接单'}
            </button>
          )}
          {actionError ? <p className="form-error">{actionError}</p> : null}
        </aside>
      </div>

      <div className="detail-layout detail-market-layout">
        <article className="detail-main">
          <section className="detail-story">
            <h2>任务说明</h2>
            <p>{task.description}</p>
          </section>

          <section className="detail-section">
            <h2>任务信息</h2>
            <dl className="detail-list detail-list-market">
              <div>
                <dt>分类</dt>
                <dd>{categoryLabelMap[task.category] ?? task.category}</dd>
              </div>
              <div>
                <dt>地点</dt>
                <dd>{task.location || '暂未指定'}</dd>
              </div>
              <div>
                <dt>期望时间</dt>
                <dd>{task.expectedTime ? new Date(task.expectedTime).toLocaleString() : '时间灵活'}</dd>
              </div>
              <div>
                <dt>发布者</dt>
                <dd>用户 #{task.requesterId}</dd>
              </div>
              <div>
                <dt>审核状态</dt>
                <dd>{auditStatusLabels[task.auditStatus ?? 'PENDING'] ?? task.auditStatus ?? '待审核'}</dd>
              </div>
              <div>
                <dt>业务状态</dt>
                <dd>{statusLabels[task.businessStatus] ?? task.businessStatus}</dd>
              </div>
            </dl>
          </section>
        </article>

        <aside className="action-panel action-panel-rich">
          <div className="action-panel-copy">
            <span className="eyebrow">安全工具</span>
            <h2>发现异常内容？</h2>
            <p className="muted">如果你认为当前任务存在异常、虚假信息或交易风险，可以直接从详情页发起举报。</p>
          </div>
          <ReportForm targetType="TASK" targetId={task.taskId} />
        </aside>
      </div>
    </section>
  )
}
