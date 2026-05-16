import { useEffect, useState, useRef } from 'react';
import { useTranslation } from 'react-i18next';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts';
import { dashboardService } from '../services/api';

const COLORS = ['#6366f1', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#06b6d4'];

interface BookingStats {
  totalBookings: number;
  paidBookings: number;
  pendingBookings: number;
  cancelledBookings: number;
  expiredBookings: number;
  totalRevenue: number;
  bookingsByDay: Record<string, number>;
  topBookedEvents: Record<string, number>;
}

export default function BookingAnalyticsPage() {
  const { t } = useTranslation();
  const [stats, setStats] = useState<BookingStats | null>(null);
  const [loading, setLoading] = useState(true);
  const loaded = useRef(false);

  useEffect(() => {
    if (loaded.current) return;
    loaded.current = true;
    dashboardService.getBookingOverview()
      .then((res) => { if (res.data?.success) setStats(res.data.data as BookingStats); })
      .catch((err) => console.error('Booking analytics error:', err))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <p style={{ color: '#94a3b8' }}>Loading...</p>;
  if (!stats) return <p style={{ color: '#94a3b8' }}>No data available. Restart booking_service.</p>;

  const fmt = (n: number) => new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(n);

  const statusData = [
    { name: t('dashboard.paidBookings'), value: stats.paidBookings },
    { name: t('dashboard.pendingBookings'), value: stats.pendingBookings },
    { name: t('dashboard.cancelledBookings'), value: stats.cancelledBookings },
    { name: t('dashboard.expiredBookings'), value: stats.expiredBookings },
  ];

  const dailyData = Object.entries(stats.bookingsByDay || {}).map(([date, count]) => ({ date: date.slice(5), bookings: count }));

  const topEvents = Object.entries(stats.topBookedEvents || {}).slice(0, 8).map(([event, count]) => ({ name: event.replace('Event #', '#'), value: count }));

  const tooltipStyle = { background: '#1e293b', border: '1px solid #334155', borderRadius: 8, color: '#e2e8f0' };

  return (
    <div>
      <h1 style={{ fontSize: 28, fontWeight: 700, color: '#fff', marginBottom: 4 }}>{t('dashboard.bookingAnalytics')}</h1>
      <p style={{ color: '#94a3b8', marginBottom: 24 }}>{t('dashboard.bookingAnalyticsSubtitle')}</p>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))', gap: 16, marginBottom: 24 }}>
        {[
          { label: t('dashboard.totalBookings'), value: stats.totalBookings },
          { label: t('dashboard.paidBookings'), value: stats.paidBookings },
          { label: t('dashboard.pendingBookings'), value: stats.pendingBookings },
          { label: t('dashboard.totalRevenue'), value: fmt(stats.totalRevenue) },
        ].map((card) => (
          <div key={card.label} style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 12, padding: 20 }}>
            <p style={{ fontSize: 13, color: '#94a3b8', marginBottom: 4 }}>{card.label}</p>
            <p style={{ fontSize: 24, fontWeight: 700, color: '#fff' }}>{String(card.value)}</p>
          </div>
        ))}
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 24, marginBottom: 24 }}>
        <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 12, padding: 20 }}>
          <h2 style={{ fontSize: 18, fontWeight: 600, color: '#fff', marginBottom: 16 }}>{t('dashboard.bookingStatus')}</h2>
          <ResponsiveContainer width="100%" height={280}>
            <PieChart>
              <Pie data={statusData} cx="50%" cy="50%" innerRadius={55} outerRadius={100} paddingAngle={4} dataKey="value">
                {statusData.map((_, i) => (<Cell key={i} fill={COLORS[i]} />))}
              </Pie>
              <Tooltip contentStyle={tooltipStyle} />
            </PieChart>
          </ResponsiveContainer>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 16, justifyContent: 'center', marginTop: 8 }}>
            {statusData.map((item, i) => (
              <div key={item.name} style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <div style={{ width: 12, height: 12, borderRadius: 2, background: COLORS[i] }} />
                <span style={{ fontSize: 13, color: '#94a3b8' }}>{item.name}</span>
              </div>
            ))}
          </div>
        </div>

        <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 12, padding: 20 }}>
          <h2 style={{ fontSize: 18, fontWeight: 600, color: '#fff', marginBottom: 16 }}>{t('dashboard.dailyBookings')}</h2>
          <ResponsiveContainer width="100%" height={280}>
            <BarChart data={dailyData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
              <XAxis dataKey="date" tick={{ fill: '#94a3b8', fontSize: 12 }} />
              <YAxis tick={{ fill: '#94a3b8', fontSize: 12 }} />
              <Tooltip contentStyle={tooltipStyle} />
              <Bar dataKey="bookings" fill="#6366f1" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      {topEvents.length > 0 && (
        <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 12, padding: 20 }}>
          <h2 style={{ fontSize: 18, fontWeight: 600, color: '#fff', marginBottom: 16 }}>{t('dashboard.topBookedEvents')}</h2>
          <ResponsiveContainer width="100%" height={300}>
            <BarChart data={topEvents} layout="vertical">
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
              <XAxis type="number" tick={{ fill: '#94a3b8', fontSize: 12 }} />
              <YAxis type="category" dataKey="name" tick={{ fill: '#94a3b8', fontSize: 12 }} width={50} />
              <Tooltip contentStyle={tooltipStyle} />
              <Bar dataKey="value" fill="#10b981" radius={[0, 4, 4, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      )}
    </div>
  );
}
