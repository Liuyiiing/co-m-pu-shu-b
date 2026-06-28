import { useEffect, useState } from 'react'
import { handleAdminReport, listAdminReports } from '../api/admin'
import type { AdminReportSummary, ReportStatus } from '../api/types'
import LoadingView from '../components/LoadingView'
import { reportStatusLabels, reportTargetTypeLabels } from '../utils/labels'

export default function AdminReportsPage() {
  const [reports, setReports] = useState<AdminReportSummary[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    async function loadInitialReports() {
      try {
        const response = await listAdminReports({ pageNum: 1, pageSize: 20 })
        if (active) {
          setReports(response.records)
        }
      } catch (caught) {
        if (active) {
          setError(caught instanceof Error ? caught.message : '涓炬姤鍒楄〃鍔犺浇澶辫触')
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    void loadInitialReports()

    return () => {
      active = false
    }
  }, [])

  async function loadReports() {
    setLoading(true)
    setError('')
    try {
      const response = await listAdminReports({ pageNum: 1, pageSize: 20 })
      setReports(response.records)
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : '举报列表加载失败')
    } finally {
      setLoading(false)
    }
  }

  async function handleReport(reportId: number, reportStatus: ReportStatus) {
    const handleResult =
      reportStatus === 'RESOLVED' ? '管理员已确认举报有效，已完成处理。' : '管理员核查后认为当前举报不成立。'
    try {
      await handleAdminReport(reportId, { reportStatus, handleResult })
      await loadReports()
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : '举报处理失败')
    }
  }

  return (
    <section className="page-surface">
      <header className="page-header">
        <div>
          <span className="eyebrow">管理后台</span>
          <h1>举报处理</h1>
        </div>
      </header>

      {loading ? <LoadingView label="正在加载举报列表" /> : null}
      {error ? <div className="notice error">{error}</div> : null}

      {!loading ? (
        <div className="task-table" role="table" aria-label="举报处理列表">
          <div className="task-row admin-report-row table-head" role="row">
            <span>举报对象</span>
            <span>举报人</span>
            <span>原因</span>
            <span>状态</span>
            <span>时间</span>
            <span>操作</span>
          </div>
          {reports.map((report) => (
            <div className="task-row admin-report-row" role="row" key={report.reportId}>
              <div className="order-title-cell">
                <strong>{reportTargetTypeLabels[report.targetType] ?? report.targetType}</strong>
                <span>目标 #{report.targetId}</span>
              </div>
              <span>用户 #{report.reporterId}</span>
              <span>{report.reasonDetail || report.reasonType}</span>
              <span className={`audit-badge audit-${report.reportStatus.toLowerCase()}`}>
                {reportStatusLabels[report.reportStatus] ?? report.reportStatus}
              </span>
              <span>{report.createdAt ? new Date(report.createdAt).toLocaleString() : '暂无'}</span>
              <div className="inline-actions">
                <button type="button" onClick={() => void handleReport(report.reportId, 'RESOLVED')}>
                  认定有效
                </button>
                <button type="button" className="ghost-button" onClick={() => void handleReport(report.reportId, 'REJECTED')}>
                  驳回举报
                </button>
              </div>
            </div>
          ))}
        </div>
      ) : null}
    </section>
  )
}
