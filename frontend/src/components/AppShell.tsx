import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useEffect, useState } from 'react'
import { clearSession, getSessionSnapshot, onSessionChange } from '../state/session'
import { roleLabels } from '../utils/labels'

type NavItem = {
  to: string
  label: string
  description: string
}

const userNavItems: NavItem[] = [
  { to: '/tasks', label: '任务大厅', description: '浏览校园任务机会' },
  { to: '/tasks/new', label: '发布任务', description: '发起新的互助需求' },
  { to: '/my-orders', label: '我的订单', description: '跟进任务成交进度' },
  { to: '/notifications', label: '通知中心', description: '查看任务状态提醒' },
  { to: '/profile', label: '个人主页', description: '查看信用与评价记录' },
]

const adminNavItems: NavItem[] = [
  { to: '/admin/tasks', label: '任务审核', description: '处理新发布任务' },
  { to: '/admin/disputes', label: '争议处理', description: '协调订单纠纷' },
  { to: '/admin/reports', label: '举报处理', description: '处置异常内容' },
  { to: '/notifications', label: '通知中心', description: '查看系统提醒' },
  { to: '/profile', label: '个人主页', description: '查看管理员身份信息' },
]

export default function AppShell() {
  const navigate = useNavigate()
  const [session, setSession] = useState(getSessionSnapshot)
  const isAdmin = session.role === 'ADMIN'
  const navItems = isAdmin ? adminNavItems : userNavItems

  useEffect(() => onSessionChange(() => setSession(getSessionSnapshot())), [])

  function handleLogout() {
    clearSession()
    navigate('/login')
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-inner">
          <button type="button" className="brand-block brand-button" onClick={() => navigate(isAdmin ? '/admin/tasks' : '/tasks')}>
            <div className="brand-mark">CH</div>
            <div>
              <strong>CampusHub</strong>
              <span>{isAdmin ? '校园平台管理工作台' : '校园互助任务平台'}</span>
            </div>
          </button>

          <nav className="top-nav" aria-label="主导航">
            {navItems.map((item) => (
              <NavLink key={item.to} to={item.to} className="top-nav-link">
                <strong>{item.label}</strong>
                <span>{item.description}</span>
              </NavLink>
            ))}
          </nav>

          <div className="session-box session-topbar">
            {session.accessToken ? (
              <>
                <div className="session-copy">
                  <span className="session-kicker">{isAdmin ? '管理员模式' : '当前账号'}</span>
                  <strong>用户 #{session.userId}</strong>
                  <small>{roleLabels[session.role ?? 'USER'] ?? session.role ?? '普通用户'}</small>
                </div>
                <button type="button" className="ghost-button topbar-action" onClick={handleLogout}>
                  退出登录
                </button>
              </>
            ) : (
              <>
                <div className="session-copy">
                  <span className="session-kicker">访客模式</span>
                  <strong>登录后即可接单与管理订单</strong>
                  <small>解锁订单、个人主页和通知中心</small>
                </div>
                <button type="button" className="primary-button topbar-action" onClick={() => navigate('/login')}>
                  立即登录
                </button>
              </>
            )}
          </div>
        </div>
      </header>

      <main className="workspace">
        <Outlet />
      </main>
    </div>
  )
}
