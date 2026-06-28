import { useState } from 'react'
import type { FormEvent } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { login, register } from '../api/auth'
import type { Role } from '../api/types'
import { saveSession } from '../state/session'

type AuthMode = 'login' | 'register'

const initialLogin = {
  studentNo: '',
  password: '',
  role: 'USER' as Role,
}

const initialRegister = {
  studentNo: '',
  password: '',
  nickname: '',
  college: '',
  phone: '',
  role: 'USER' as Role,
}

const marketplaceHighlights = [
  '把跑腿、学习、代办等校园需求集中到一个平台里。',
  '让有信用记录的同学更容易接到适合自己的任务。',
  '通过凭证、评价和通知把每笔任务闭环跑通。',
]

export default function AuthPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const from = typeof location.state?.from === 'string' ? location.state.from : '/tasks'
  const [mode, setMode] = useState<AuthMode>('login')
  const [loginForm, setLoginForm] = useState(initialLogin)
  const [registerForm, setRegisterForm] = useState(initialRegister)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleLogin(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setSubmitting(true)
    setError('')
    setMessage('')

    try {
      const response = await login(loginForm)
      saveSession({
        accessToken: response.accessToken,
        refreshToken: response.refreshToken,
        userId: response.userId,
        role: response.role,
      })
      navigate(response.role === 'ADMIN' ? '/admin/tasks' : from, { replace: true })
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : '登录失败')
    } finally {
      setSubmitting(false)
    }
  }

  async function handleRegister(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setSubmitting(true)
    setError('')
    setMessage('')

    try {
      await register(registerForm)
      setRegisterForm(initialRegister)
      setMode('login')
      setMessage('注册成功，请登录后继续。')
      setLoginForm((value) => ({ ...value, role: registerForm.role }))
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : '注册失败')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-panel">
        <div className="auth-copy">
          <span className="eyebrow">校园互助任务市场</span>
          <h1>把零散的校园需求，整理成清晰可追踪的任务协作。</h1>
          <p>CampusHub 用更清爽的产品化方式，把发布、接单、确认、评价和通知串成一条完整的校园互助流程。</p>

          <div className="auth-feature-grid">
            {marketplaceHighlights.map((item) => (
              <article key={item} className="auth-feature-card">
                <span className="auth-feature-dot" aria-hidden="true" />
                <p>{item}</p>
              </article>
            ))}
          </div>

          <div className="hero-stats">
            <div>
              <strong>全天</strong>
              <span>随时浏览校园任务</span>
            </div>
            <div>
              <strong>双向</strong>
              <span>评价与信用闭环</span>
            </div>
            <div>
              <strong>统一</strong>
              <span>订单、提醒与举报入口</span>
            </div>
          </div>
        </div>

        <div className="auth-form-panel">
          <div className="auth-heading">
            <span className="eyebrow">{mode === 'login' ? '欢迎回来' : '创建账号'}</span>
            <h2>{mode === 'login' ? '进入你的校园工作台' : '创建你的校园身份'}</h2>
          </div>

          <div className="segmented segmented-hero" role="tablist" aria-label="认证模式">
            <button type="button" className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')}>
              登录
            </button>
            <button type="button" className={mode === 'register' ? 'active' : ''} onClick={() => setMode('register')}>
              注册
            </button>
          </div>

          {mode === 'login' ? (
            <form className="form-stack auth-form-stack" onSubmit={handleLogin}>
              <label>
                账号身份
                <select
                  value={loginForm.role}
                  onChange={(event) => setLoginForm((value) => ({ ...value, role: event.target.value as Role }))}
                >
                  <option value="USER">普通用户</option>
                  <option value="ADMIN">管理员</option>
                </select>
              </label>
              <label>
                学号
                <input
                  value={loginForm.studentNo}
                  onChange={(event) => setLoginForm((value) => ({ ...value, studentNo: event.target.value }))}
                  autoComplete="username"
                  placeholder="例如 20240001"
                  required
                />
              </label>
              <label>
                密码
                <input
                  type="password"
                  value={loginForm.password}
                  onChange={(event) => setLoginForm((value) => ({ ...value, password: event.target.value }))}
                  autoComplete="current-password"
                  placeholder="请输入密码"
                  required
                />
              </label>
              {error ? <p className="form-error">{error}</p> : null}
              {message ? <p className="form-message">{message}</p> : null}
              <button type="submit" className="primary-button full-width" disabled={submitting}>
                登录
              </button>
            </form>
          ) : (
            <form className="form-stack auth-form-stack" onSubmit={handleRegister}>
              <label>
                注册身份
                <select
                  value={registerForm.role}
                  onChange={(event) => setRegisterForm((value) => ({ ...value, role: event.target.value as Role }))}
                >
                  <option value="USER">普通用户</option>
                  <option value="ADMIN">管理员</option>
                </select>
              </label>
              <label>
                学号
                <input
                  value={registerForm.studentNo}
                  onChange={(event) => setRegisterForm((value) => ({ ...value, studentNo: event.target.value }))}
                  autoComplete="username"
                  placeholder="请输入你的学号"
                  required
                />
              </label>
              <label>
                密码
                <input
                  type="password"
                  value={registerForm.password}
                  onChange={(event) => setRegisterForm((value) => ({ ...value, password: event.target.value }))}
                  autoComplete="new-password"
                  placeholder="请设置登录密码"
                  required
                />
              </label>
              <label>
                昵称
                <input
                  value={registerForm.nickname}
                  onChange={(event) => setRegisterForm((value) => ({ ...value, nickname: event.target.value }))}
                  placeholder="其他同学看到的名字"
                  required
                />
              </label>
              <label>
                学院
                <input
                  value={registerForm.college}
                  onChange={(event) => setRegisterForm((value) => ({ ...value, college: event.target.value }))}
                  placeholder="可选填写"
                />
              </label>
              <label>
                手机号
                <input
                  value={registerForm.phone}
                  onChange={(event) => setRegisterForm((value) => ({ ...value, phone: event.target.value }))}
                  placeholder="可选填写"
                />
              </label>
              {error ? <p className="form-error">{error}</p> : null}
              <button type="submit" className="primary-button full-width" disabled={submitting}>
                创建账号
              </button>
            </form>
          )}
        </div>
      </section>
    </main>
  )
}
