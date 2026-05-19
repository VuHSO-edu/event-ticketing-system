import { useEffect, useState, useRef, useCallback } from 'react';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import { eventService, fileService } from '../services/api';
import type { EventResponse } from '../types/api';

const num = (n: number) => n?.toLocaleString() || '0';

export default function OrganizerDashboardPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const [events, setEvents] = useState<EventResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const loaded = useRef(false);

  const loadEvents = useCallback(async () => {
    setLoading(true);
    try {
      const response = await eventService.getEvents({ size: 100 });
      if (response.data.success) {
        setEvents(response.data.data.content);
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
    loadEvents();
  }, [loadEvents]);

  if (loading) return <div style={{ color: '#fff', padding: 40, fontSize: 18 }}>Loading dashboard...</div>;
  if (error) return <div style={{ color: '#f87171', padding: 40, background: 'rgba(239,68,68,0.15)', borderRadius: 10, border: '1px solid rgba(239,68,68,0.3)', fontSize: 14 }}>{error}</div>;

  const publishedCount = events.filter(e => e.eventStatus === 'PUBLISHED').length;
  const draftCount = events.filter(e => e.eventStatus === 'DRAFT').length;
  const scheduledCount = events.filter(e => e.publishStatus === 'SCHEDULED').length;
  const cancelledCount = events.filter(e => e.eventStatus === 'CANCELLED').length;

  return (
    <div>
      <h1 style={{ fontSize: 26, fontWeight: 700, color: '#fff', margin: '0 0 4px' }}>{t('dashboard.organizer.title')}</h1>
      <p style={{ color: '#64748b', fontSize: 13, margin: '0 0 24px' }}>{t('dashboard.organizer.subtitle')}</p>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 16, marginBottom: 24 }}>
        {[
          { label: t('dashboard.totalEvents'), value: num(events.length), sub: `${num(publishedCount)} ${t('dashboard.publishedEvents')}`, icon: 'event', color: '#6366f1' },
          { label: t('dashboard.publishedEvents'), value: num(publishedCount), sub: `${num(scheduledCount)} ${t('dashboard.scheduledEvents')}`, icon: 'publish', color: '#10b981' },
          { label: t('dashboard.organizer.draftEvents'), value: num(draftCount), sub: `${num(cancelledCount)} ${t('dashboard.cancelledEvents')}`, icon: 'description', color: '#f59e0b' },
          { label: t('events.category'), value: num(new Set(events.map(e => e.category).filter(Boolean)).size), sub: `${t('dashboard.totalEvents')} total`, icon: 'category', color: '#06b6d4' },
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

      <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 10, padding: 20 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
          <h3 style={{ fontSize: 15, fontWeight: 600, color: '#fff', margin: 0 }}>{t('dashboard.organizer.recentEvents')}</h3>
          <button
            onClick={() => navigate('/organizer/events')}
            style={{
              background: 'rgba(99,102,241,0.15)',
              border: '1px solid rgba(99,102,241,0.3)',
              borderRadius: 8,
              padding: '6px 14px',
              color: '#a5b4fc',
              fontSize: 12,
              cursor: 'pointer',
              fontWeight: 500,
            }}
          >
            {t('nav.manageEvents')} →
          </button>
        </div>

        {events.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '40px 20px' }}>
            <span className="material-symbols-outlined" style={{ fontSize: 48, color: '#475569', marginBottom: 12, display: 'block' }}>event</span>
            <p style={{ color: '#94a3b8', fontSize: 14, marginBottom: 16 }}>{t('dashboard.organizer.noEvents')}</p>
            <button
              onClick={() => navigate('/organizer/events')}
              style={{
                background: '#6366f1',
                border: 'none',
                borderRadius: 8,
                padding: '10px 24px',
                color: '#fff',
                fontSize: 14,
                cursor: 'pointer',
                fontWeight: 600,
              }}
            >
              {t('dashboard.organizer.createFirst')}
            </button>
          </div>
        ) : (
          <div style={{ overflowX: 'auto' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ borderBottom: '1px solid #334155' }}>
                  <th style={{ padding: '10px 16px', textAlign: 'left', fontSize: 11, color: '#64748b', textTransform: 'uppercase', letterSpacing: 0.5, fontWeight: 600 }}>
                    {t('dashboard.organizer.eventName')}
                  </th>
                  <th style={{ padding: '10px 16px', textAlign: 'left', fontSize: 11, color: '#64748b', textTransform: 'uppercase', letterSpacing: 0.5, fontWeight: 600 }}>
                    {t('events.location')}
                  </th>
                  <th style={{ padding: '10px 16px', textAlign: 'left', fontSize: 11, color: '#64748b', textTransform: 'uppercase', letterSpacing: 0.5, fontWeight: 600 }}>
                    {t('events.date')}
                  </th>
                  <th style={{ padding: '10px 16px', textAlign: 'left', fontSize: 11, color: '#64748b', textTransform: 'uppercase', letterSpacing: 0.5, fontWeight: 600 }}>
                    {t('common.status')}
                  </th>
                </tr>
              </thead>
              <tbody>
                {events.slice(0, 10).map((event) => (
                  <tr key={event.id} style={{ borderBottom: '1px solid #1e293b' }}>
                    <td style={{ padding: '10px 16px' }}>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                        {event.fileId && (
                          <img
                            src={fileService.getFileUrl(event.fileId)}
                            alt={event.title}
                            style={{ width: 36, height: 36, borderRadius: 6, objectFit: 'cover' }}
                          />
                        )}
                        <span style={{ color: '#e2e8f0', fontSize: 13 }}>{event.title}</span>
                      </div>
                    </td>
                    <td style={{ padding: '10px 16px', color: '#94a3b8', fontSize: 13 }}>{event.location}</td>
                    <td style={{ padding: '10px 16px', color: '#94a3b8', fontSize: 13 }}>
                      {new Date(event.eventDate).toLocaleDateString()}
                    </td>
                    <td style={{ padding: '10px 16px' }}>
                      <span style={{
                        display: 'inline-flex',
                        alignItems: 'center',
                        padding: '2px 10px',
                        borderRadius: 20,
                        fontSize: 11,
                        fontWeight: 600,
                        textTransform: 'uppercase',
                        letterSpacing: 0.5,
                        ...(event.eventStatus === 'PUBLISHED'
                          ? { background: 'rgba(16,185,129,0.15)', color: '#34d399', border: '1px solid rgba(16,185,129,0.3)' }
                          : event.eventStatus === 'DRAFT'
                          ? { background: 'rgba(245,158,11,0.15)', color: '#fbbf24', border: '1px solid rgba(245,158,11,0.3)' }
                          : event.eventStatus === 'CANCELLED'
                          ? { background: 'rgba(239,68,68,0.15)', color: '#f87171', border: '1px solid rgba(239,68,68,0.3)' }
                          : { background: 'rgba(100,116,139,0.15)', color: '#94a3b8', border: '1px solid rgba(100,116,139,0.3)' }
                        ),
                      }}>
                        {t(`events.eventStatus.${event.eventStatus.toLowerCase()}`)}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
