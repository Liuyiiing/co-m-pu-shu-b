import { useEffect, useState } from 'react'
import { listAdminDisputes, resolveDispute } from '../api/admin'
import type { AdminDisputeSummary } from '../api/types'
import LoadingView from '../components/LoadingView'
import StatusBadge from '../components/StatusBadge'

export default function AdminDisputesPage() {
  const [items, setItems] = useState<AdminDisputeSummary[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    async function loadInitialData() {
      try {
        const response = await listAdminDisputes(1, 20)
        if (active) {
          setItems(response.records)
        }
      } catch (caught) {
        if (active) {
          setError(caught instanceof Error ? caught.message : '浜夎鍒楄〃鍔犺浇澶辫触')
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    void loadInitialData()

    return () => {
      active = false
    }
  }, [])

  async function loadData() {
    setLoading(true)
    setError('')
    try {
      const response = await listAdminDisputes(1, 20)
      setItems(response.records)
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : '争议列表加载失败')
    } finally {
      setLoading(false)
    }
  }

  async function handleResolve(orderId: number, providerAtFault: boolean) {
    const resolution = providerAtFault
      ? '管理员核验完成凭据与争议原因后，认定接单者未按要求完成任务。'
      : '管理员核验完成凭据与争议原因后，认定接单者已完成任务，发布者争议不成立。'
    try {
      await resolveDispute(orderId, { providerAtFault, resolution })
      await loadData()
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : '争议处理失败')
    }
  }

  return (
    <section className="page-surface">
      <header className="page-header">
        <div>
          <span className="eyebrow">管理后台</span>
          <h1>争议订单处理</h1>
        </div>
      </header>

      {loading ? <LoadingView label="正在加载争议订单" /> : null}
      {error ? <div className="notice error">{error}</div> : null}

      {!loading ? (
        <div className="admin-card-grid">
          {items.map((item) => (
            <article className="admin-card" key={item.orderId}>
              <div className="badge-pair">
                <StatusBadge status={item.taskStatus} />
                <StatusBadge status={item.orderStatus} />
              </div>
              <h2>{item.taskTitle}</h2>
              <p className="muted">订单 #{item.orderId}</p>
              <dl className="detail-list single-column">
                <div>
                  <dt>发布者</dt>
                  <dd>{item.requesterNickname ?? `用户 #${item.requesterId}`}</dd>
                </div>
                <div>
                  <dt>接单者</dt>
                  <dd>{item.providerNickname ?? `用户 #${item.providerId}`}</dd>
                </div>
                <div>
                  <dt>争议原因</dt>
                  <dd>{item.disputeReason || '未填写'}</dd>
                </div>
              </dl>
              <div>
                <strong>完成凭据</strong>
                <ul className="plain-list">
                  {item.completionProofs.map((proof, index) => (
                    <li key={`${item.orderId}-${index}`}>
                      <span>{proof.proofType}</span>
                      <p>{proof.contentText || proof.storageUrl || '无内容'}</p>
                    </li>
                  ))}
                </ul>
              </div>
              <div className="inline-actions">
                <button type="button" onClick={() => void handleResolve(item.orderId, false)}>
                  判定发布者有错
                </button>
                <button type="button" className="danger-button" onClick={() => void handleResolve(item.orderId, true)}>
                  判定接单者有错
                </button>
              </div>
            </article>
          ))}
        </div>
      ) : null}
    </section>
  )
}
