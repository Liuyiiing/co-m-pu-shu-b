import type { OrderStatus, TaskStatus } from '../api/types'
import { statusLabels } from '../utils/status-labels'

type StatusBadgeProps = {
  status: TaskStatus | OrderStatus | string
}

export default function StatusBadge({ status }: StatusBadgeProps) {
  return <span className={`status-badge status-${status.toLowerCase()}`}>{statusLabels[status] ?? status}</span>
}
