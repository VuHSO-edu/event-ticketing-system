import { useEffect, useState, useRef } from 'react';
import { useTranslation } from 'react-i18next';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, LineChart, Line } from 'recharts';
import { dashboardService } from '../services/api';

interface RevenueStats {
  totalRevenue: number;
  revenueByDay: Record<string, number>;
  revenueByEvent: Record<string, number>;
}

export default function RevenuePage() {
  const { t } = useTranslation();
  const [stats, setStats] = useState<RevenueStats | null>(null);
  const [loading, setLoading] = useState(true);
  const loaded = useRef(false);

  useEffect(() => {
    if (loaded.current) return;
    loaded.current = true;
    dashboardService.getRevenueStats()
      .then((res) => { if (res.data?.success) setStats(res.data.data as RevenueStats); })
      .catch((err) => console.error('Revenue error:', err))
      .finally(() => setLoading(false));
  }, []);

  const fmt = (n: number) => new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(n);
  const tooltipStyle = { background: '#1e293b', border: '1px solid #334155', borderRadius: 8, color: '#e2e8f0' };

  if (loading) return <p style={{ color: '#94a3b8' }}>Loading...</p>;
  if (!stats) return <p style={{ color: '#94a3b8' }}>No data available. Restart booking_service.</p>;

  const dailyRevenue = Object.entries(stats.revenueByDay || {}).map(([date, rev]) => ({ date: date.slice(5), revenue: rev }));
  const eventRevenue = Object.entries(stats.revenueByEvent || {}).sort(([, a], [, b]) => b - a).slice(0, 10).map(([event, rev]) => ({ name: event.replace('Event #', '#'), revenue: rev }));

  return (
    <div>
      <h1 style={{ fontSize: 28, fontWeight: 700, color: '#fff', marginBottom: 4 }}>{t('dashboard.revenue')}</h1>
      <p style={{ color: '#94a3b8', marginBottom: 24 }}>{t('dashboard.revenueSubtitle')}</p>

      <div style={{ background: 'linear-gradient(135deg, rgba(6,182,212,0.1), rgba(139,92,246,0.1))', border: '1px solid rgba(6,182,212,0.2)', borderRadius: 12, padding: 24, marginBottom: 24, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <p style={{ fontSize: 13, color: '#94a3b8', marginBottom: 4 }}>{t('dashboard.totalRevenue')}</p>
          <p style={{ fontSize: 36, fontWeight: 700, color: '#22d3ee' }}>{fmt(stats.totalRevenue)}</p>
        </div>
        <span className="material-symbols-outlined" style={{ fontSize: 48, color: 'rgba(6,182,212,0.3)' }}>payments</span>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 24 }}>
        <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 12, padding: 20 }}>
          <h2 style={{ fontSize: 18, fontWeight: 600, color: '#fff', marginBottom: 16 }}>{t('dashboard.revenueTrend')}</h2>
          <ResponsiveContainer width="100%" height={280}>
            <LineChart data={dailyRevenue}>
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
              <XAxis dataKey="date" tick={{ fill: '#94a3b8', fontSize: 12 }} />
              <YAxis tick={{ fill: '#94a3b8', fontSize: 12 }} tickFormatter={(v) => `$${v}`} />
              <Tooltip contentStyle={tooltipStyle} formatter={(v) => [fmt(Number(v)), t('dashboard.revenue')]} />
              <Line type="monotone" dataKey="revenue" stroke="#06b6d4" strokeWidth={2} dot={{ fill: '#06b6d4', r: 4 }} />
            </LineChart>
          </ResponsiveContainer>
        </div>

        <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 12, padding: 20 }}>
          <h2 style={{ fontSize: 18, fontWeight: 600, color: '#fff', marginBottom: 16 }}>{t('dashboard.revenueByEvent')}</h2>
          <ResponsiveContainer width="100%" height={280}>
            <BarChart data={eventRevenue} layout="vertical">
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
              <XAxis type="number" tick={{ fill: '#94a3b8', fontSize: 12 }} tickFormatter={(v) => `$${v}`} />
              <YAxis type="category" dataKey="name" tick={{ fill: '#94a3b8', fontSize: 12 }} width={50} />
              <Tooltip contentStyle={tooltipStyle} formatter={(v) => [fmt(Number(v)), t('dashboard.revenue')]} />
              <Bar dataKey="revenue" fill="#06b6d4" radius={[0, 4, 4, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}
