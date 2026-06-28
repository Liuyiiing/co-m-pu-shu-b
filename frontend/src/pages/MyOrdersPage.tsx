import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { listProviderTaskOrders, listRequesterTaskOrders } from '../api/orders'
import type { ProviderTaskOrderSummary, RequesterTaskOrderSummary } from '../api/types'
import EmptyState from '../components/EmptyState'
import LoadingView from '../components/LoadingView'
import StatusBadge from '../components/StatusBadge'

type TabKey = 'requester' | 'provider'

export default function MyOrdersPage() {
  const [tab, setTab] = useState<TabKey>('requester')
  const [requesterItems, setRequesterItems] = useState<RequesterTaskOrderSummary[]>([])
  const [providerItems, setProviderItems] = useState<ProviderTaskOrderSummary[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    async function load() {
      try {
        const [requesterPage, providerPage] = await Promise.all([
          listRequesterTaskOrders(1, 20),
          listProviderTaskOrders(1, 20),
        ])
        if (!active) {
          return
        }
        setRequesterItems(requesterPage.records)
        setProviderItems(providerPage.records)
      } catch (caught) {
        if (active) {
          setError(caught instanceof Error ? caught.message : '订单管理加载失败')
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    void load()

    return () => {
      active = false
    }
  }, [])

  const currentItems = tab === 'requester' ? requesterItems : providerItems

  return (
    <section className="page-surface">
      <header className="page-header">
        <div>
          <span className="eyebrow">订单中心</span>
          <h1>订单管理</h1>
        </div>
      </header>

      <div className="segmented order-segmented">
        <button type="button" className={tab === 'requester' ? 'active' : ''} onClick={() => setTab('requester')}>
          我发布的任务
        </button>
        <button type="button" className={tab === 'provider' ? 'active' : ''} onClick={() => setTab('provider')}>
          我接取的任务
        </button>
      </div>

      {loading ? <LoadingView label="正在加载订单管理" /> : null}
      {error ? <div className="notice error">{error}</div> : null}

      {!loading && !error && currentItems.length === 0 ? (
        <EmptyState
          title={tab === 'requester' ? '还没有发布任务' : '还没有接取任务'}
          description={
            tab === 'requester'
              ? '先去发布一个任务，接单后会在这里统一管理。'
              : '去任务大厅接一个任务，进度和状态会在这里显示。'
          }
          action={<Link to={tab === 'requester' ? '/tasks/new' : '/tasks'}>{tab === 'requester' ? '去发布任务' : '去任务大厅'}</Link>}
        />
      ) : null}

      {!loading && !error && tab === 'requester' && requesterItems.length > 0 ? (
        <div className="task-table" role="table" aria-label="我发布的任务列表">
          <div className="task-row order-row table-head" role="row">
            <span>任务</span>
            <span>接单人</span>
            <span>任务状态</span>
            <span>订单状态</span>
            <span>时间</span>
            <span>操作</span>
          </div>
          {requesterItems.map((item) => (
            <div className="task-row order-row" role="row" key={`requester-${item.taskId}`}>
              <div className="order-title-cell">
                <strong>{item.title}</strong>
                <span>
                  {item.category} · {Number(item.reward).toFixed(2)} 元
                </span>
              </div>
              <span>{item.providerNickname ?? (item.providerId ? `用户 #${item.providerId}` : '暂未接单')}</span>
              <StatusBadge status={item.taskStatus} />
              <span>{item.orderStatus ? <StatusBadge status={item.orderStatus} /> : <span className="muted">未生成订单</span>}</span>
              <span>{formatTime(item.acceptedAt ?? item.expectedTime ?? item.updatedAt)}</span>
              <div className="inline-actions">
                <Link to={`/tasks/${item.taskId}`}>任务详情</Link>
                {item.orderId ? <Link to={`/orders/${item.orderId}`}>订单详情</Link> : null}
              </div>
            </div>
          ))}
        </div>
      ) : null}

      {!loading && !error && tab === 'provider' && providerItems.length > 0 ? (
        <div className="task-table" role="table" aria-label="我接取的任务列表">
          <div className="task-row order-row table-head" role="row">
            <span>任务</span>
            <span>发布人</span>
            <span>任务状态</span>
            <span>订单状态</span>
            <span>时间</span>
            <span>操作</span>
          </div>
          {providerItems.map((item) => (
            <div className="task-row order-row" role="row" key={`provider-${item.orderId}`}>
              <div className="order-title-cell">
                <strong>{item.title}</strong>
                <span>
                  {item.category} · {Number(item.reward).toFixed(2)} 元
                </span>
              </div>
              <span>{item.requesterNickname ?? `用户 #${item.requesterId}`}</span>
              <StatusBadge status={item.taskStatus} />
              <StatusBadge status={item.orderStatus} />
              <span>{formatTime(item.acceptedAt ?? item.expectedTime ?? item.updatedAt)}</span>
              <div className="inline-actions">
                <Link to={`/tasks/${item.taskId}`}>任务详情</Link>
                <Link to={`/orders/${item.orderId}`}>订单详情</Link>
              </div>
            </div>
          ))}
        </div>
      ) : null}
    </section>
  )
}

function formatTime(value?: string | null) {
  if (!value) {
    return '暂无'
  }
  return new Date(value).toLocaleString()
}
