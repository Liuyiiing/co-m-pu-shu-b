import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { fetchCurrentUser } from '../api/auth'
import { listUserReviews } from '../api/reviews'
import type { CurrentUser, Review } from '../api/types'
import EmptyState from '../components/EmptyState'
import LoadingView from '../components/LoadingView'
import ReportForm from '../components/ReportForm'
import { getAccessToken } from '../state/session'
import { roleLabels } from '../utils/labels'

export default function ProfilePage() {
  const hasToken = Boolean(getAccessToken())
  const [profile, setProfile] = useState<CurrentUser | null>(null)
  const [reviews, setReviews] = useState<Review[]>([])
  const [loading, setLoading] = useState(hasToken)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!hasToken) {
      return
    }

    let active = true
    fetchCurrentUser()
      .then(async (user) => {
        if (!active) {
          return
        }
        setProfile(user)
        try {
          const reviewItems = await listUserReviews(user.userId)
          if (active) {
            setReviews(reviewItems)
          }
        } catch {
          if (active) {
            setReviews([])
          }
        }
      })
      .catch((caught) => {
        if (active) {
          setError(caught instanceof Error ? caught.message : '个人信息加载失败')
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
  }, [hasToken])

  if (loading) {
    return <LoadingView label="正在加载个人信息" />
  }

  if (!hasToken) {
    return (
      <section className="page-surface">
        <EmptyState
          title="请先登录"
          description="登录后可以查看信用分、评价和校园认证状态。"
          action={<Link to="/login">去登录</Link>}
        />
      </section>
    )
  }

  if (error || !profile) {
    return (
      <section className="page-surface">
        <div className="notice error">{error || '暂无个人信息'}</div>
      </section>
    )
  }

  return (
    <section className="page-surface">
      <header className="page-header">
        <div>
          <span className="eyebrow">个人主页</span>
          <h1>{profile.nickname}</h1>
        </div>
        <span className="role-pill">{roleLabels[profile.role] ?? profile.role}</span>
      </header>

      <div className="metrics-grid">
        <div>
          <span>学号</span>
          <strong>{profile.studentNo}</strong>
        </div>
        <div>
          <span>信用分</span>
          <strong>{profile.creditScore ?? 100}</strong>
        </div>
        <div>
          <span>完成任务</span>
          <strong>{profile.completedTaskCount ?? 0}</strong>
        </div>
        <div>
          <span>好评</span>
          <strong>{profile.positiveReviewCount ?? 0}</strong>
        </div>
        <div>
          <span>差评</span>
          <strong>{profile.negativeReviewCount ?? 0}</strong>
        </div>
      </div>

      <section className="profile-details">
        <dl className="detail-list">
          <div>
            <dt>学院</dt>
            <dd>{profile.college || '未填写'}</dd>
          </div>
          <div>
            <dt>手机</dt>
            <dd>{profile.phoneMasked || '未绑定'}</dd>
          </div>
          <div>
            <dt>校园认证</dt>
            <dd>{profile.campusVerified ? '已认证' : '未认证'}</dd>
          </div>
        </dl>
      </section>

      <section className="split-section single">
        <div>
          <h2>最近评价</h2>
          {reviews.length > 0 ? (
            <ul className="review-list">
              {reviews.map((review) => (
                <li key={review.reviewId}>
                  <div>
                    <strong>{review.rating} 分</strong>
                    <span>订单 #{review.orderId}</span>
                  </div>
                  <p>{review.content || '未填写评价内容'}</p>
                  <ReportForm targetType="REVIEW" targetId={review.reviewId} />
                </li>
              ))}
            </ul>
          ) : (
            <p className="muted">暂无评价记录</p>
          )}
        </div>
      </section>
    </section>
  )
}
