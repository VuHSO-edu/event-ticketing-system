import { useEffect, useState, useRef } from 'react';
import { dashboardService } from '../services/api';

const num = (n: number) => n?.toLocaleString() || '0';
const fmt = (n: number) => new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(n);

export default function DashboardPage() {
  const [data, setData] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const loaded = useRef(false);

  useEffect(() => {
    if (loaded.current) return;
    loaded.current = true;
    Promise.all([
      dashboardService.getEventOverview(),
      dashboardService.getBookingOverview(),
    ])
      .then(([ev, bk]: any[]) => {
        setData({ ...(ev?.data?.data || {}), ...(bk?.data?.data || {}) });
        setLoading(false);
      })
      .catch((e: any) => {
        setError(String(e?.message || e));
        setLoading(false);
      });
  }, []);

  if (loading) return <div style={{ color: '#fff', padding: 40, fontSize: 18 }}>Loading dashboard...</div>;
  if (error) return <div style={{ color: '#f87171', padding: 40, background: 'rgba(239,68,68,0.15)', borderRadius: 10, border: '1px solid rgba(239,68,68,0.3)', fontSize: 14 }}>{error}</div>;
  if (!data) return <div style={{ color: '#94a3b8', padding: 40 }}>No data.</div>;

  return (
    <div>
      <h1 style={{ fontSize: 26, fontWeight: 700, color: '#fff', margin: '0 0 4px' }}>Dashboard Overview</h1>
      <p style={{ color: '#64748b', fontSize: 13, margin: '0 0 24px' }}>Real-time system metrics</p>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 16, marginBottom: 24 }}>
        {[
          { label: 'Total Events', value: num(data.totalEvents), sub: `${num(data.publishedEvents)} published`, icon: 'event', color: '#6366f1' },
          { label: 'Total Revenue', value: fmt(data.totalRevenue || 0), sub: `${num(data.paidBookings)} paid`, icon: 'payments', color: '#06b6d4' },
          { label: 'Total Bookings', value: num(data.totalBookings), sub: `${num(data.pendingBookings)} pending`, icon: 'shopping_cart', color: '#10b981' },
          { label: 'Categories', value: num(Object.keys(data.eventsByCategory || {}).length), sub: `${num(data.scheduledEvents)} scheduled`, icon: 'category', color: '#f59e0b' },
        ].map((c) => (
          <div key={c.label} style={{ background: '#1e293b', border: '1px solid #334155', borderLeft: `3px solid ${c.color}`, borderRadius: 10, padding: 18 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
              <div>
                <p style={{ fontSize: 11, color: '#64748b', textTransform: 'uppercase', letterSpacing: 0.5, margin: '0 0 6px' }}>{c.label}</p>
                <p style={{ fontSize: 24, fontWeight: 700, color: '#fff', margin: '0 0 4px' }}>{c.value}</p>
                <p style={{ fontSize: 11, color: '#475569', margin: 0 }}>{c.sub}</p>
              </div>
              <span className="material-symbols-outlined" style={{ fontSize: 24, color: c.color, opacity: 0.5 }}>{c.icon}</span>
            </div>
          </div>
        ))}
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16 }}>
        {/* Booking Status Table */}
        <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 10, padding: 20 }}>
          <h3 style={{ fontSize: 15, fontWeight: 600, color: '#fff', margin: '0 0 16px' }}>Booking Status</h3>
          {['paidBookings', 'pendingBookings', 'cancelledBookings', 'expiredBookings'].map((key, i) => {
            const colors = ['#10b981', '#f59e0b', '#ef4444', '#6b7280'];
            const labels = ['Paid', 'Pending', 'Cancelled', 'Expired'];
            const val = data[key] || 0;
            const pct = data.totalBookings > 0 ? Math.round(val / data.totalBookings * 100) : 0;
            return (
              <div key={key} style={{ marginBottom: 12 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 4 }}>
                  <span style={{ fontSize: 12, color: '#94a3b8' }}>{labels[i]}</span>
                  <span style={{ fontSize: 12, color: '#e2e8f0', fontWeight: 600 }}>{num(val)} ({pct}%)</span>
                </div>
                <div style={{ height: 6, background: '#334155', borderRadius: 3, overflow: 'hidden' }}>
                  <div style={{ height: '100%', width: `${pct}%`, background: colors[i], borderRadius: 3 }} />
                </div>
              </div>
            );
          })}
        </div>

        {/* Events by Category */}
        <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 10, padding: 20 }}>
          <h3 style={{ fontSize: 15, fontWeight: 600, color: '#fff', margin: '0 0 16px' }}>Events by Category</h3>
          {data.eventsByCategory && Object.keys(data.eventsByCategory).length > 0 ? (
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
              {(Object.entries(data.eventsByCategory) as [string, number][]).map(([cat, count]) => (
                <span key={cat} style={{ background: 'rgba(99,102,241,0.1)', border: '1px solid rgba(99,102,241,0.2)', borderRadius: 20, padding: '6px 14px', fontSize: 12, color: '#a5b4fc' }}>
                  {cat} <strong>{count}</strong>
                </span>
              ))}
            </div>
          ) : <p style={{ color: '#475569', fontSize: 13 }}>No categories yet.</p>}
        </div>
      </div>

      {/* Top Booked Events */}
      {data.topBookedEvents && Object.keys(data.topBookedEvents).length > 0 && (
        <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 10, padding: 20, marginTop: 16 }}>
          <h3 style={{ fontSize: 15, fontWeight: 600, color: '#fff', margin: '0 0 12px' }}>Top Booked Events</h3>
          {(Object.entries(data.topBookedEvents) as [string, number][]).slice(0, 10).map(([event, count], i) => (
            <div key={event} style={{ display: 'flex', justifyContent: 'space-between', padding: '8px 12px', borderRadius: 6, marginBottom: 6, background: i % 2 === 0 ? 'rgba(255,255,255,0.02)' : 'transparent' }}>
              <div style={{ display: 'flex', gap: 12, alignItems: 'center' }}>
                <span style={{ color: '#475569', fontSize: 12, width: 24 }}>#{i + 1}</span>
                <span style={{ color: '#e2e8f0', fontSize: 13 }}>{event.replace('Event #', '#')}</span>
              </div>
              <span style={{ color: '#a5b4fc', fontSize: 13, fontWeight: 600 }}>{num(count)} bookings</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
