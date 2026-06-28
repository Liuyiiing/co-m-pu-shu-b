import { useEffect, useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import { Link, useParams } from 'react-router-dom'
import { confirmCompletion, getOrder, submitCompletion } from '../api/orders'
import { createReview } from '../api/reviews'
import type { OrderDetail } from '../api/types'
import LoadingView from '../components/LoadingView'
import StatusBadge from '../components/StatusBadge'
import { getCurrentUserId } from '../state/session'

export default function OrderDetailPage() {
  const { orderId } = useParams()
  const currentUserId = getCurrentUserId()
  const [order, setOrder] = useState<OrderDetail | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [proofText, setProofText] = useState('')
  const [confirmationRemark, setConfirmationRemark] = useState('')
  const [disputeReason, setDisputeReason] = useState('')
  const [rating, setRating] = useState(5)
  const [reviewContent, setReviewContent] = useState('')
  const [message, setMessage] = useState('')

  const revieweeId = useMemo(() => {
    if (!order || !currentUserId) {
      return null
    }
    if (currentUserId === order.requesterId) {
      return order.providerId
    }
    if (currentUserId === order.providerId) {
      return order.requesterId
    }
    return null
  }, [currentUserId, order])

  useEffect(() => {
    if (!orderId) {
      return
    }

    let active = true
    getOrder(orderId)
      .then((response) => {
        if (active) {
          setOrder(response)
        }
      })
      .catch((caught) => {
        if (active) {
          setError(caught instanceof Error ? caught.message : '订单加载失败')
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
  }, [orderId])

  async function handleProof(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!orderId || !proofText.trim()) {
      return
    }

    setMessage('')
    try {
      const response = await submitCompletion(orderId, {
        proofs: [{ proofType: 'TEXT', contentText: proofText.trim() }],
        remark: proofText.trim(),
      })
      setOrder(response)
      setProofText('')
      setMessage('完成凭证已提交')
    } catch (caught) {
      setMessage(caught instanceof Error ? caught.message : '提交失败')
    }
  }

  async function handleConfirm(approved: boolean) {
    if (!orderId) {
      return
    }

    setMessage('')
    try {
      const response = await confirmCompletion(orderId, {
        approved,
        remark: approved ? confirmationRemark : undefined,
        disputeReason: approved ? undefined : disputeReason,
      })
      setOrder(response)
      setConfirmationRemark('')
      setDisputeReason('')
      setMessage(approved ? '已确认完成' : '已发起争议')
    } catch (caught) {
      setMessage(caught instanceof Error ? caught.message : '确认失败')
    }
  }

  async function handleReview(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!orderId || !revieweeId) {
      return
    }

    setMessage('')
    try {
      await createReview(orderId, { revieweeId, rating, content: reviewContent })
      setReviewContent('')
      setRating(5)
      setMessage('评价已提交')
    } catch (caught) {
      setMessage(caught instanceof Error ? caught.message : '评价失败')
    }
  }

  if (loading) {
    return <LoadingView label="正在加载订单" />
  }

  if (error || !order) {
    return (
      <section className="page-surface">
        <div className="notice error">{error || '订单不存在'}</div>
        <Link to="/tasks">返回任务大厅</Link>
      </section>
    )
  }

  const canSubmitProof = currentUserId === order.providerId && order.orderStatus === 'ACCEPTED'
  const canConfirm = currentUserId === order.requesterId && order.orderStatus === 'PENDING_CONFIRM'
  const canReview = order.orderStatus === 'COMPLETED' && revieweeId !== null

  return (
    <section className="page-surface">
      <header className="page-header">
        <div>
          <span className="eyebrow">订单 #{order.orderId}</span>
          <h1>订单详情</h1>
        </div>
        <div className="badge-pair">
          <StatusBadge status={order.orderStatus} />
          <StatusBadge status={order.taskStatus} />
        </div>
      </header>

      <div className="metrics-grid">
        <div>
          <span>任务</span>
          <strong>#{order.taskId}</strong>
        </div>
        <div>
          <span>发布者</span>
          <strong>#{order.requesterId}</strong>
        </div>
        <div>
          <span>接单者</span>
          <strong>#{order.providerId}</strong>
        </div>
      </div>

      {canSubmitProof ? (
        <form className="action-strip" onSubmit={handleProof}>
          <label>
            完成说明
            <textarea value={proofText} onChange={(event) => setProofText(event.target.value)} rows={3} required />
          </label>
          <button type="submit">提交完成</button>
        </form>
      ) : null}

      {canConfirm ? (
        <div className="action-strip">
          <label>
            确认备注
            <input value={confirmationRemark} onChange={(event) => setConfirmationRemark(event.target.value)} />
          </label>
          <label>
            争议原因
            <input value={disputeReason} onChange={(event) => setDisputeReason(event.target.value)} />
          </label>
          <div className="inline-actions">
            <button type="button" onClick={() => void handleConfirm(true)}>
              确认完成
            </button>
            <button type="button" className="danger-button" onClick={() => void handleConfirm(false)}>
              发起争议
            </button>
          </div>
        </div>
      ) : null}

      {canReview ? (
        <form className="action-strip" onSubmit={handleReview}>
          <div className="review-target">评价对象 #{revieweeId}</div>
          <label>
            评分
            <select value={rating} onChange={(event) => setRating(Number(event.target.value))}>
              <option value={5}>5 分</option>
              <option value={4}>4 分</option>
              <option value={3}>3 分</option>
              <option value={2}>2 分</option>
              <option value={1}>1 分</option>
            </select>
          </label>
          <label>
            评价内容
            <textarea value={reviewContent} onChange={(event) => setReviewContent(event.target.value)} rows={3} />
          </label>
          <button type="submit">提交评价</button>
        </form>
      ) : null}

      {message ? <div className="notice">{message}</div> : null}

      <section className="split-section">
        <div>
          <h2>完成凭证</h2>
          {order.completionProofs.length > 0 ? (
            <ul className="plain-list">
              {order.completionProofs.map((proof, index) => (
                <li key={`${proof.proofType}-${index}`}>
                  <span>{proof.proofType}</span>
                  <p>{proof.contentText || proof.storageUrl || '无内容'}</p>
                </li>
              ))}
            </ul>
          ) : (
            <p className="muted">暂未提交凭证</p>
          )}
        </div>
        <div>
          <h2>状态日志</h2>
          {order.statusLogs.length > 0 ? (
            <ol className="timeline">
              {order.statusLogs.map((log, index) => (
                <li key={`${log.actionType}-${index}`}>
                  <strong>{log.actionType}</strong>
                  <span>
                    {log.fromStatus ?? '开始'} → {log.toStatus}
                  </span>
                  <small>{log.createdAt ? new Date(log.createdAt).toLocaleString() : ''}</small>
                </li>
              ))}
            </ol>
          ) : (
            <p className="muted">暂无日志</p>
          )}
        </div>
      </section>
    </section>
  )
}
