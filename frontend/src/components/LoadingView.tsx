type LoadingViewProps = {
  label?: string
}

export default function LoadingView({ label = '加载中' }: LoadingViewProps) {
  return (
    <div className="state-view" role="status">
      <span className="loader" aria-hidden="true" />
      <span>{label}</span>
    </div>
  )
}
