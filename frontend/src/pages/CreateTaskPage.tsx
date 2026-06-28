import { useState } from 'react'
import type { FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { createTask } from '../api/tasks'

const initialForm = {
  title: '',
  description: '',
  category: '代取',
  location: '',
  expectedTime: '',
  reward: '0',
}

export default function CreateTaskPage() {
  const navigate = useNavigate()
  const [form, setForm] = useState(initialForm)
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')

    const reward = Number(form.reward)
    if (!form.title.trim() || !form.description.trim() || !form.category.trim()) {
      setError('标题、描述和分类不能为空')
      return
    }
    if (Number.isNaN(reward) || reward < 0) {
      setError('赏金不能为负数')
      return
    }

    setSubmitting(true)
    try {
      const response = await createTask({
        title: form.title.trim(),
        description: form.description.trim(),
        category: form.category,
        location: form.location.trim(),
        expectedTime: form.expectedTime || null,
        reward,
      })
      navigate(`/tasks/${response.taskId}`)
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : '发布任务失败')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <section className="page-surface narrow">
      <header className="page-header">
        <div>
          <span className="eyebrow">发布任务</span>
          <h1>发布任务</h1>
          <p className="muted">任务发布后会先进入待审核状态，审核通过后才会展示在任务大厅。</p>
        </div>
      </header>

      <form className="form-grid" onSubmit={handleSubmit}>
        <label>
          标题
          <input value={form.title} onChange={(event) => setForm((value) => ({ ...value, title: event.target.value }))} required />
        </label>
        <label>
          分类
          <select value={form.category} onChange={(event) => setForm((value) => ({ ...value, category: event.target.value }))}>
            <option value="代取">代取</option>
            <option value="学习">学习</option>
            <option value="跑腿">跑腿</option>
            <option value="维修">维修</option>
            <option value="其他">其他</option>
          </select>
        </label>
        <label className="span-2">
          描述
          <textarea
            rows={6}
            value={form.description}
            onChange={(event) => setForm((value) => ({ ...value, description: event.target.value }))}
            required
          />
        </label>
        <label>
          地点
          <input value={form.location} onChange={(event) => setForm((value) => ({ ...value, location: event.target.value }))} />
        </label>
        <label>
          期望时间
          <input
            type="datetime-local"
            value={form.expectedTime}
            onChange={(event) => setForm((value) => ({ ...value, expectedTime: event.target.value }))}
          />
        </label>
        <label>
          赏金
          <input
            type="number"
            min="0"
            step="0.01"
            value={form.reward}
            onChange={(event) => setForm((value) => ({ ...value, reward: event.target.value }))}
            required
          />
        </label>
        {error ? <p className="form-error span-2">{error}</p> : null}
        <div className="inline-actions span-2">
          <button type="submit" disabled={submitting}>
            发布
          </button>
          <button type="button" className="ghost-button" onClick={() => navigate('/tasks')}>
            返回
          </button>
        </div>
      </form>
    </section>
  )
}
