import { useEffect, useState, useRef, useCallback } from 'react';
import { useTranslation } from 'react-i18next';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell, Legend } from 'recharts';
import { eventService, organizerService } from '../services/api';
import type { OrganizerBookingStatisticsDTO } from '../types/api';

const COLORS = ['#6366f1', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#06b6d4', '#ec4899', '#f97316'];

const num = (n: number) => n?.toLocaleString() || '0';

export default function OrganizerStatisticsPage() {
  const { t } = useTranslation();
  const [stats, setStats] = useState<OrganizerBookingStatisticsDTO | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const loaded = useRef(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const evResp = await eventService.getEvents({ size: 100 });
      if (!evResp.data.success) {
        setError('Failed to load events');
        return;
      }
      const evs = evResp.data.data.content;

      if (evs.length > 0) {
        const eventIds = evs.map(e => e.id);
        const statResp = await organizerService.getStatistics(eventIds);
        if (statResp.data.success) {
          setStats(statResp.data.data);
        }
      }
    } catch (err) {
      setError(String((err as Error)?.message || err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (loaded.current) return;
    loaded.current = true;
    loadData();
  }, [loadData]);

  if (loading) return <div style={{ color: '#fff', padding: 40, fontSize: 18 }}>{t('common.loading')}</div>;

  return (
    <div>
      <h1 style={{ fontSize: 26, fontWeight: 700, color: '#fff', margin: '0 0 4px' }}>{t('organizer.statistics.title')}</h1>
      <p style={{ color: '#64748b', fontSize: 13, margin: '0 0 24px' }}>{t('organizer.statistics.subtitle')}</p>

      {error && (
        <div style={{ color: '#f87171', padding: '10px 16px', background: 'rgba(239,68,68,0.15)', borderRadius: 8, border: '1px solid rgba(239,68,68,0.3)', fontSize: 13, marginBottom: 16 }}>
          {error}
        </div>
      )}

      {!stats ? (
        <div style={{ textAlign: 'center', padding: 60, background: '#1e293b', borderRadius: 10, border: '1px solid #334155' }}>
          <span className="material-symbols-outlined" style={{ fontSize: 48, color: '#475569', marginBottom: 12, display: 'block' }}>bar_chart</span>
          <p style={{ color: '#94a3b8', fontSize: 14 }}>{t('organizer.statistics.noData')}</p>
        </div>
      ) : (
        <>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 16, marginBottom: 24 }}>
            {[
              { label: t('dashboard.totalBookings'), value: num(stats.totalBookings), icon: 'confirmation_number', color: '#6366f1' },
              { label: t('dashboard.totalRevenue'), value: '$' + num(stats.totalRevenue), icon: 'payments', color: '#10b981' },
              { label: t('dashboard.paidBookings'), value: num(stats.paidBookings), icon: 'check_circle', color: '#06b6d4' },
              { label: t('dashboard.pendingBookings'), value: num(stats.pendingBookings), icon: 'hourglass_empty', color: '#f59e0b' },
            ].map((c) => (
              <div key={c.label} style={{ background: '#1e293b', border: '1px solid #334155', borderLeft: `3px solid ${c.color}`, borderRadius: 10, padding: 18 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                  <div>
                    <p style={{ fontSize: 11, color: '#64748b', textTransform: 'uppercase', letterSpacing: 0.5, margin: '0 0 6px' }}>{c.label}</p>
                    <p style={{ fontSize: 24, fontWeight: 700, color: '#fff', margin: 0 }}>{c.value}</p>
                  </div>
                  <span className="material-symbols-outlined" style={{ fontSize: 24, color: c.color, opacity: 0.5 }}>{c.icon}</span>
                </div>
              </div>
            ))}
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20, marginBottom: 24 }}>
            <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 10, padding: 20 }}>
              <h3 style={{ fontSize: 14, fontWeight: 600, color: '#fff', margin: '0 0 16px' }}>{t('dashboard.bookingStatus')}</h3>
              <div style={{ display: 'flex', justifyContent: 'center' }}>
                <ResponsiveContainer width="100%" height={260}>
                  <PieChart>
                    <Pie
                      data={[
                        { name: t('bookings.status.paid'), value: stats.paidBookings },
                        { name: t('bookings.status.pending'), value: stats.pendingBookings },
                        { name: t('bookings.status.cancelled'), value: stats.cancelledBookings },
                        { name: t('bookings.status.expired'), value: stats.expiredBookings },
                      ].filter(d => d.value > 0)}
                      cx="50%" cy="50%" innerRadius={55} outerRadius={100}
                      paddingAngle={4} dataKey="value"
                    >
                      {COLORS.map((color, i) => (
                        <Cell key={i} fill={color} />
                      ))}
                    </Pie>
                    <Tooltip
                      contentStyle={{ background: '#0f1119', border: '1px solid #334155', borderRadius: 8, color: '#e2e8f0', fontSize: 12 }}
                    />
                    <Legend
                      formatter={(value: string) => <span style={{ color: '#94a3b8', fontSize: 12 }}>{value}</span>}
                    />
                  </PieChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 10, padding: 20 }}>
              <h3 style={{ fontSize: 14, fontWeight: 600, color: '#fff', margin: '0 0 16px' }}>{t('dashboard.dailyBookings')}</h3>
              <ResponsiveContainer width="100%" height={260}>
                <BarChart data={Object.entries(stats.bookingsByDay || {}).map(([day, count]) => ({ day, count }))}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                  <XAxis dataKey="day" tick={{ fill: '#64748b', fontSize: 11 }} />
                  <YAxis tick={{ fill: '#64748b', fontSize: 11 }} />
                  <Tooltip
                    contentStyle={{ background: '#0f1119', border: '1px solid #334155', borderRadius: 8, color: '#e2e8f0', fontSize: 12 }}
                  />
                  <Bar dataKey="count" fill="#6366f1" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20 }}>
            <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 10, padding: 20 }}>
              <h3 style={{ fontSize: 14, fontWeight: 600, color: '#fff', margin: '0 0 16px' }}>{t('dashboard.topBookedEvents')}</h3>
              {Object.keys(stats.bookingsByEvent || {}).length === 0 ? (
                <p style={{ color: '#64748b', fontSize: 13, textAlign: 'center', padding: 40 }}>{t('organizer.statistics.noData')}</p>
              ) : (
                <ResponsiveContainer width="100%" height={300}>
                  <BarChart
                    layout="vertical"
                    data={Object.entries(stats.bookingsByEvent || {})
                      .sort(([, a], [, b]) => b - a)
                      .slice(0, 10)
                      .map(([event, count]) => ({ event, count }))}
                  >
                    <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                    <XAxis type="number" tick={{ fill: '#64748b', fontSize: 11 }} />
                    <YAxis type="category" dataKey="event" tick={{ fill: '#94a3b8', fontSize: 11 }} width={80} />
                    <Tooltip
                      contentStyle={{ background: '#0f1119', border: '1px solid #334155', borderRadius: 8, color: '#e2e8f0', fontSize: 12 }}
                    />
                    <Bar dataKey="count" fill="#06b6d4" radius={[0, 4, 4, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              )}
            </div>

            <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 10, padding: 20 }}>
              <h3 style={{ fontSize: 14, fontWeight: 600, color: '#fff', margin: '0 0 16px' }}>{t('dashboard.revenueByEvent')}</h3>
              {Object.keys(stats.revenueByEvent || {}).length === 0 ? (
                <p style={{ color: '#64748b', fontSize: 13, textAlign: 'center', padding: 40 }}>{t('organizer.statistics.noData')}</p>
              ) : (
                <ResponsiveContainer width="100%" height={300}>
                  <BarChart
                    layout="vertical"
                    data={Object.entries(stats.revenueByEvent || {})
                      .sort(([, a], [, b]) => b - a)
                      .slice(0, 10)
                      .map(([event, revenue]) => ({ event, revenue }))}
                  >
                    <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                    <XAxis type="number" tick={{ fill: '#64748b', fontSize: 11 }} />
                    <YAxis type="category" dataKey="event" tick={{ fill: '#94a3b8', fontSize: 11 }} width={80} />
                    <Tooltip
                      contentStyle={{ background: '#0f1119', border: '1px solid #334155', borderRadius: 8, color: '#e2e8f0', fontSize: 12 }}
                      formatter={(value) => [`$${Number(value).toLocaleString()}`, '']}
                    />
                    <Bar dataKey="revenue" fill="#10b981" radius={[0, 4, 4, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              )}
            </div>
          </div>
        </>
      )}
    </div>
  );
}
