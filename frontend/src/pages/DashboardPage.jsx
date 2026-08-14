import DashboardCard from '../components/DashboardCard'
import Navbar from '../components/Navbar'

const DASHBOARD_ITEMS = [
  {
    title: 'Uzyskaj rekomendacje',
    description: 'Wybierz algorytm i gatunki, a następnie wygeneruj playlistę.',
    to: '/recommendations',
  },
  {
    title: 'Twoje playlisty',
    description: 'Przejrzyj zapisane playlisty i odsłuchaj dostępne fragmenty.',
    to: '/playlists',
  },
  {
    title: 'Poprzednio oceniane utwory',
    description: 'Sprawdź historię i zmień swoje oceny.',
    to: '/ratings',
  },
]

function DashboardPage() {
  return (
    <main className="app-shell panel-shell">
      <Navbar />
      <section className="panel-card dashboard-panel">
        <div className="section-heading">
          <h1>Panel główny</h1>
          <p>Wybierz obszar aplikacji, z którego chcesz skorzystać.</p>
        </div>

        <div className="dashboard-grid">
          {DASHBOARD_ITEMS.map((item) => (
            <DashboardCard
              key={item.to}
              title={item.title}
              description={item.description}
              to={item.to}
            />
          ))}
        </div>
      </section>
    </main>
  )
}

export default DashboardPage
