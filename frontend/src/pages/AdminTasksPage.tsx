import { useEffect, useState } from 'react'
import { auditTask, listAdminTasks } from '../api/admin'
import type { AdminTaskSummary, AuditStatus } from '../api/types'
import EmptyState from '../components/EmptyState'
import LoadingView from '../components/LoadingView'
import StatusBadge from '../components/StatusBadge'
import { auditStatusLabels } from '../utils/labels'

export default function AdminTasksPage() {
  const [tasks, setTasks] = useState<AdminTaskSummary[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    async function loadInitialTasks() {
      try {
        const response = await listAdminTasks({ auditStatus: 'PENDING', pageNum: 1, pageSize: 20 })
        if (active) {
          setTasks(response.records)
        }
      } catch (caught) {
        if (active) {
          setError(caught instanceof Error ? caught.message : '寰呭鏍镐换鍔″姞杞藉け璐?')
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    void loadInitialTasks()

    return () => {
      active = false
    }
  }, [])

  async function loadTasks() {
    setLoading(true)
    setError('')
    try {
      const response = await listAdminTasks({ auditStatus: 'PENDING', pageNum: 1, pageSize: 20 })
      setTasks(response.records)
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : '待审核任务加载失败')
    } finally {
      setLoading(false)
    }
  }

  async function handleAudit(taskId: number, auditStatus: AuditStatus) {
    const remark =
      auditStatus === 'APPROVED'
        ? '管理员已审核通过，任务现在会进入任务大厅供普通用户接单。'
        : '管理员认为当前任务信息不完整或不适合发布，请修改后重新提交。'

    try {
      await auditTask(taskId, { auditStatus, remark })
      await loadTasks()
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : '任务审核失败')
    }
  }

  return (
    <section className="page-surface">
      <header className="page-header">
        <div>
          <span className="eyebrow">管理后台</span>
          <h1>待审核任务</h1>
          <p className="muted">这里只显示刚发布、尚未进入任务大厅的任务。</p>
        </div>
      </header>

      {loading ? <LoadingView label="正在加载待审核任务" /> : null}
      {error ? <div className="notice error">{error}</div> : null}

      {!loading && !error && tasks.length === 0 ? (
        <EmptyState title="当前没有待审核任务" description="新发布的任务会先进入这里，审核通过后才会展示在任务大厅。" />
      ) : null}

      {!loading && !error && tasks.length > 0 ? (
        <div className="task-table" role="table" aria-label="待审核任务列表">
          <div className="task-row admin-row table-head" role="row">
            <span>任务</span>
            <span>发布者</span>
            <span>任务状态</span>
            <span>审核状态</span>
            <span>发布时间</span>
            <span>操作</span>
          </div>
          {tasks.map((task) => (
            <div className="task-row admin-row" role="row" key={task.taskId}>
              <div className="order-title-cell">
                <strong>{task.title}</strong>
                <span>
                  {task.category} · {Number(task.reward).toFixed(2)} 元
                </span>
              </div>
              <span>{task.requesterNickname ?? `用户 #${task.requesterId}`}</span>
              <StatusBadge status={task.businessStatus} />
              <span className={`audit-badge audit-${task.auditStatus.toLowerCase()}`}>
                {auditStatusLabels[task.auditStatus] ?? task.auditStatus}
              </span>
              <span>{task.createdAt ? new Date(task.createdAt).toLocaleString() : '暂无'}</span>
              <div className="inline-actions">
                <button type="button" onClick={() => void handleAudit(task.taskId, 'APPROVED')}>
                  通过
                </button>
                <button type="button" className="danger-button" onClick={() => void handleAudit(task.taskId, 'REJECTED')}>
                  驳回
                </button>
              </div>
            </div>
          ))}
        </div>
      ) : null}
    </section>
  )
}
