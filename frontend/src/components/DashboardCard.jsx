import { Link } from 'react-router-dom'

function DashboardCard({ title, description, to }) {
  return (
    <Link to={to} className="dashboard-card">
      <div className="dashboard-card-content">
        <h2>{title}</h2>
        <p>{description}</p>
      </div>
      <span className="dashboard-card-action">Otwórz →</span>
    </Link>
  )
}

export default DashboardCard
