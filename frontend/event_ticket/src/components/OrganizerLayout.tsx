import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';

const S = {
  layout: { display: 'flex', minHeight: 'calc(100vh - 64px)', marginTop: 64 } as React.CSSProperties,
  sidebar: { width: 240, background: '#0f1119', borderRight: '1px solid #1e293b', padding: '20px 0', flexShrink: 0 } as React.CSSProperties,
  navItem: { display: 'flex', alignItems: 'center', gap: 12, padding: '10px 20px', textDecoration: 'none', fontSize: 14, color: '#94a3b8', transition: 'all 0.15s', borderLeft: '3px solid transparent' } as React.CSSProperties,
  navItemActive: { color: '#a5b4fc', background: 'rgba(99,102,241,0.08)', borderLeft: '3px solid #6366f1' } as React.CSSProperties,
  content: { flex: 1, padding: '28px 32px', background: '#0a0b14', minHeight: 'calc(100vh - 64px)', overflow: 'auto' } as React.CSSProperties,
  sectionTitle: { fontSize: 11, fontWeight: 700, color: '#475569', textTransform: 'uppercase', letterSpacing: '1.5px', padding: '16px 20px 8px', margin: 0 } as React.CSSProperties,
  icon: { fontSize: 20, width: 24, textAlign: 'center' as const },
};

const navItems = [
  { section: 'MAIN', items: [
    { to: '/organizer/dashboard', icon: 'dashboard', label: 'nav.dashboard' },
  ]},
  { section: 'MANAGEMENT', items: [
    { to: '/organizer/events', icon: 'event', label: 'nav.manageEvents' },
    { to: '/organizer/attendees', icon: 'group', label: 'nav.attendees' },
  ]},
  { section: 'ANALYTICS', items: [
    { to: '/organizer/statistics', icon: 'bar_chart', label: 'nav.statistics' },
  ]},
];

export default function OrganizerLayout() {
  const { t } = useTranslation();
  const location = useLocation();
  const isDashboard = location.pathname === '/organizer/dashboard';

  const getStyle = (isActive: boolean): React.CSSProperties =>
    isActive ? { ...S.navItem, ...S.navItemActive } : S.navItem;

  return (
    <div style={S.layout}>
      <nav style={S.sidebar}>
        <div style={{ padding: '0 20px 20px', borderBottom: '1px solid #1e293b', marginBottom: 4 }}>
          <span style={{ fontSize: 13, fontWeight: 700, color: '#10b981', letterSpacing: 0.5 }}>ORGANIZER PANEL</span>
        </div>
        {navItems.map((group) => (
          <div key={group.section}>
            <p style={S.sectionTitle}>{group.section}</p>
            {group.items.map((item) => (
              <NavLink key={item.to} to={item.to} style={({ isActive }) => getStyle(isActive)}>
                <span className="material-symbols-outlined" style={S.icon}>{item.icon}</span>
                {t(item.label)}
              </NavLink>
            ))}
          </div>
        ))}
      </nav>
      <main style={S.content}>
        {!isDashboard && (
          <NavLink
            to="/organizer/dashboard"
            style={{
              display: 'inline-flex', alignItems: 'center', gap: 6,
              color: '#94a3b8', fontSize: 12, textDecoration: 'none',
              marginBottom: 16, padding: '4px 0',
              transition: 'color 0.15s',
            }}
          >
            <span className="material-symbols-outlined" style={{ fontSize: 16 }}>arrow_back</span>
            {t('dashboard.backToDashboard')}
          </NavLink>
        )}
        <Outlet />
      </main>
    </div>
  );
}
