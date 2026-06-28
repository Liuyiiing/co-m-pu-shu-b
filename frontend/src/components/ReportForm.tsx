import { useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { createReport } from '../api/reviews'
import type { ReportTargetType } from '../api/types'
import { getAccessToken } from '../state/session'

type ReportFormProps = {
  targetType: ReportTargetType
  targetId: number
}

export default function ReportForm({ targetType, targetId }: ReportFormProps) {
  const navigate = useNavigate()
  const location = useLocation()
  const [open, setOpen] = useState(false)
  const [reasonType, setReasonType] = useState('内容异常')
  const [reasonDetail, setReasonDetail] = useState('')
  const [message, setMessage] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit() {
    setSubmitting(true)
    setMessage('')
    try {
      await createReport({ targetType, targetId, reasonType, reasonDetail })
      setMessage('举报已提交')
      setReasonDetail('')
      setOpen(false)
    } catch (error) {
      setMessage(error instanceof Error ? error.message : '举报提交失败')
    } finally {
      setSubmitting(false)
    }
  }

  if (!open) {
    return (
      <div className="report-entry">
        <button
          type="button"
          className="link-button"
          onClick={() => {
            if (!getAccessToken()) {
              navigate('/login', { state: { from: location.pathname } })
              return
            }
            setOpen(true)
          }}
        >
          举报
        </button>
        {message ? <span>{message}</span> : null}
      </div>
    )
  }

  return (
    <div className="report-box">
      <label>
        原因
        <select value={reasonType} onChange={(event) => setReasonType(event.target.value)}>
          <option value="内容异常">内容异常</option>
          <option value="虚假信息">虚假信息</option>
          <option value="交易风险">交易风险</option>
          <option value="其他">其他</option>
        </select>
      </label>
      <label>
        说明
        <textarea value={reasonDetail} onChange={(event) => setReasonDetail(event.target.value)} rows={3} />
      </label>
      <div className="inline-actions">
        <button type="button" onClick={handleSubmit} disabled={submitting}>
          提交举报
        </button>
        <button type="button" className="ghost-button" onClick={() => setOpen(false)}>
          取消
        </button>
      </div>
      {message ? <p className="form-message">{message}</p> : null}
    </div>
  )
}
