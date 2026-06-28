import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { listNotifications, markNotificationRead } from '../api/notifications'
import type { NotificationItem } from '../api/types'
import EmptyState from '../components/EmptyState'
import LoadingView from '../components/LoadingView'

function relatedLink(item: NotificationItem) {
  if (item.relatedType === 'TASK' && item.relatedId) {
    return `/tasks/${item.relatedId}`
  }
  if (item.relatedType === 'ORDER' && item.relatedId) {
    return `/orders/${item.relatedId}`
  }
  return null
}

export default function NotificationsPage() {
  const [notifications, setNotifications] = useState<NotificationItem[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    listNotifications()
      .then((items) => {
        if (active) {
          setNotifications(items)
        }
      })
      .catch((caught) => {
        if (active) {
          setError(caught instanceof Error ? caught.message : '通知加载失败')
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
  }, [])

  async function handleRead(notificationId: number) {
    setNotifications((items) => items.map((item) => (item.notificationId === notificationId ? { ...item, isRead: true } : item)))
    try {
      await markNotificationRead(notificationId)
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : '标记已读失败')
      setNotifications((items) => items.map((item) => (item.notificationId === notificationId ? { ...item, isRead: false } : item)))
    }
  }

  return (
    <section className="page-surface">
      <header className="page-header">
        <div>
          <span className="eyebrow">通知中心</span>
          <h1>通知</h1>
        </div>
      </header>

      {loading ? <LoadingView label="正在加载通知" /> : null}
      {error ? <div className="notice error">{error}</div> : null}

      {!loading && !error && notifications.length === 0 ? (
        <EmptyState title="暂无通知" description="接单、提交完成、评价等状态变化会在这里出现。" />
      ) : null}

      <ul className="notification-list">
        {notifications.map((item) => {
          const link = relatedLink(item)
          return (
            <li key={item.notificationId} className={item.isRead ? 'read' : ''}>
              <div>
                <strong>{item.title}</strong>
                <p>{item.content}</p>
                <small>{item.createdAt ? new Date(item.createdAt).toLocaleString() : item.notificationType}</small>
              </div>
              <div className="notification-actions">
                {link ? <Link to={link}>查看</Link> : null}
                <button type="button" className="ghost-button" onClick={() => void handleRead(item.notificationId)} disabled={item.isRead}>
                  {item.isRead ? '已读' : '标记已读'}
                </button>
              </div>
            </li>
          )
        })}
      </ul>
    </section>
  )
}
