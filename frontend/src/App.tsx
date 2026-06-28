import { BrowserRouter, Navigate, Route, Routes, useLocation } from 'react-router-dom'
import type { ReactElement } from 'react'
import AppShell from './components/AppShell'
import AuthPage from './pages/AuthPage'
import CreateTaskPage from './pages/CreateTaskPage'
import AdminDisputesPage from './pages/AdminDisputesPage'
import AdminReportsPage from './pages/AdminReportsPage'
import AdminTasksPage from './pages/AdminTasksPage'
import MyOrdersPage from './pages/MyOrdersPage'
import NotificationsPage from './pages/NotificationsPage'
import OrderDetailPage from './pages/OrderDetailPage'
import ProfilePage from './pages/ProfilePage'
import TaskDetailPage from './pages/TaskDetailPage'
import TaskListPage from './pages/TaskListPage'
import { getAccessToken, getSessionSnapshot } from './state/session'
import './App.css'

function RequireAuth({ children }: { children: ReactElement }) {
  const location = useLocation()

  if (!getAccessToken()) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />
  }

  return children
}

function RequireAdmin({ children }: { children: ReactElement }) {
  const location = useLocation()
  const session = getSessionSnapshot()

  if (!session.accessToken) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />
  }
  if (session.role !== 'ADMIN') {
    return <Navigate to="/tasks" replace />
  }
  return children
}

function RequireUser({ children }: { children: ReactElement }) {
  const location = useLocation()
  const session = getSessionSnapshot()

  if (!session.accessToken) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />
  }
  if (session.role === 'ADMIN') {
    return <Navigate to="/admin/tasks" replace />
  }
  return children
}

function HomeRedirect() {
  const session = getSessionSnapshot()
  return <Navigate to={session.role === 'ADMIN' ? '/admin/tasks' : '/tasks'} replace />
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<AuthPage />} />
        <Route element={<AppShell />}>
          <Route index element={<HomeRedirect />} />
          <Route path="/tasks" element={<TaskListPage />} />
          <Route
            path="/tasks/new"
            element={
              <RequireUser>
                <CreateTaskPage />
              </RequireUser>
            }
          />
          <Route path="/tasks/:taskId" element={<TaskDetailPage />} />
          <Route
            path="/my-orders"
            element={
              <RequireUser>
                <MyOrdersPage />
              </RequireUser>
            }
          />
          <Route
            path="/orders/:orderId"
            element={
              <RequireUser>
                <OrderDetailPage />
              </RequireUser>
            }
          />
          <Route
            path="/profile"
            element={
              <RequireAuth>
                <ProfilePage />
              </RequireAuth>
            }
          />
          <Route
            path="/notifications"
            element={
              <RequireAuth>
                <NotificationsPage />
              </RequireAuth>
            }
          />
          <Route
            path="/admin/tasks"
            element={
              <RequireAdmin>
                <AdminTasksPage />
              </RequireAdmin>
            }
          />
          <Route
            path="/admin/disputes"
            element={
              <RequireAdmin>
                <AdminDisputesPage />
              </RequireAdmin>
            }
          />
          <Route
            path="/admin/reports"
            element={
              <RequireAdmin>
                <AdminReportsPage />
              </RequireAdmin>
            }
          />
        </Route>
        <Route path="*" element={<HomeRedirect />} />
      </Routes>
    </BrowserRouter>
  )
}
