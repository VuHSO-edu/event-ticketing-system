import { useEffect, useState, useCallback, useRef } from 'react';
import { useTranslation } from 'react-i18next';
import { eventService, organizerService } from '../services/api';
import type { EventResponse, OrganizerAttendeeDTO } from '../types/api';

const num = (n: number | string) => (typeof n === 'number' ? n.toLocaleString() : String(n));

const statusBadge = (status: string, t: (key: string) => string) => {
  const colors: Record<string, { bg: string; color: string; border: string }> = {
    PAID: { bg: 'rgba(16,185,129,0.15)', color: '#34d399', border: 'rgba(16,185,129,0.3)' },
    PENDING: { bg: 'rgba(245,158,11,0.15)', color: '#fbbf24', border: 'rgba(245,158,11,0.3)' },
    CANCELLED: { bg: 'rgba(239,68,68,0.15)', color: '#f87171', border: 'rgba(239,68,68,0.3)' },
    EXPIRED: { bg: 'rgba(100,116,139,0.15)', color: '#94a3b8', border: 'rgba(100,116,139,0.3)' },
  };
  const c = colors[status] || colors.EXPIRED;
  return (
    <span style={{
      display: 'inline-flex', alignItems: 'center', padding: '2px 10px',
      borderRadius: 20, fontSize: 11, fontWeight: 600, textTransform: 'uppercase',
      letterSpacing: 0.5, background: c.bg, color: c.color, border: `1px solid ${c.border}`,
    }}>
      {t(`bookings.status.${status.toLowerCase()}`)}
    </span>
  );
};

export default function OrganizerAttendeesPage() {
  const { t } = useTranslation();
  const [events, setEvents] = useState<EventResponse[]>([]);
  const [selectedEventId, setSelectedEventId] = useState<number | null>(null);
  const [attendees, setAttendees] = useState<OrganizerAttendeeDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [loadingAttendees, setLoadingAttendees] = useState(false);
  const [error, setError] = useState('');
  const loaded = useRef(false);

  const loadEvents = useCallback(async () => {
    setLoading(true);
    try {
      const response = await eventService.getEvents({ size: 100 });
      if (response.data.success) {
        const evs = response.data.data.content;
        setEvents(evs);
        if (evs.length > 0) {
          setSelectedEventId(evs[0].id);
          return evs[0].id;
        }
      }
    } catch (err) {
      setError(String((err as Error)?.message || err));
    } finally {
      setLoading(false);
    }
    return null;
  }, []);

  const loadAttendees = useCallback(async (eventId: number) => {
    setLoadingAttendees(true);
    try {
      const response = await organizerService.getAttendees(eventId);
      if (response.data.success) {
        setAttendees(response.data.data);
      }
    } catch (err) {
      setError(String((err as Error)?.message || err));
    } finally {
      setLoadingAttendees(false);
    }
  }, []);

  useEffect(() => {
    if (loaded.current) return;
    loaded.current = true;
    loadEvents();
  }, [loadEvents]);

  useEffect(() => {
    if (selectedEventId !== null) {
      // eslint-disable-next-line react-hooks/set-state-in-effect
      loadAttendees(selectedEventId);
    }
  }, [selectedEventId, loadAttendees]);

  const selectedEvent = events.find(e => e.id === selectedEventId);

  const handleExport = async () => {
    if (!selectedEventId) return;
    const eventTitle = selectedEvent?.title || '';
    try {
      await organizerService.downloadAttendeesExport(selectedEventId, eventTitle);
    } catch (err) {
      setError(String((err as Error)?.message || err));
    }
  };

  if (loading) return <div style={{ color: '#fff', padding: 40, fontSize: 18 }}>{t('common.loading')}</div>;

  return (
    <div>
      <h1 style={{ fontSize: 26, fontWeight: 700, color: '#fff', margin: '0 0 4px' }}>{t('organizer.attendees.title')}</h1>
      <p style={{ color: '#64748b', fontSize: 13, margin: '0 0 24px' }}>{t('organizer.attendees.subtitle')}</p>

      {error && (
        <div style={{ color: '#f87171', padding: '10px 16px', background: 'rgba(239,68,68,0.15)', borderRadius: 8, border: '1px solid rgba(239,68,68,0.3)', fontSize: 13, marginBottom: 16 }}>
          {error}
        </div>
      )}

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20, gap: 16 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
          <label style={{ color: '#94a3b8', fontSize: 13, fontWeight: 500 }}>{t('organizer.attendees.selectEvent')}:</label>
          <select
            value={selectedEventId || ''}
            onChange={(e) => setSelectedEventId(Number(e.target.value))}
            style={{
              background: '#1e293b', border: '1px solid #334155', borderRadius: 8,
              color: '#e2e8f0', padding: '8px 12px', fontSize: 13, minWidth: 280,
              cursor: 'pointer',
            }}
          >
            {events.map((event) => (
              <option key={event.id} value={event.id}>
                {event.title} ({event.eventStatus})
              </option>
            ))}
          </select>
        </div>
        <button
          onClick={handleExport}
          disabled={!selectedEventId || attendees.length === 0}
          style={{
            display: 'inline-flex', alignItems: 'center', gap: 8,
            background: attendees.length > 0 ? '#10b981' : '#334155',
            border: 'none', borderRadius: 8, padding: '8px 18px',
            color: '#fff', fontSize: 13, cursor: attendees.length > 0 ? 'pointer' : 'not-allowed',
            fontWeight: 600, opacity: attendees.length > 0 ? 1 : 0.5,
          }}
        >
          <span className="material-symbols-outlined" style={{ fontSize: 18 }}>download</span>
          {t('organizer.attendees.exportExcel')}
        </button>
      </div>

      {selectedEvent && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 12, marginBottom: 20 }}>
          {[
            { label: t('dashboard.totalBookings'), value: num(attendees.length), icon: 'confirmation_number', color: '#6366f1' },
            { label: t('dashboard.paidBookings'), value: num(attendees.filter(a => a.status === 'PAID').length), icon: 'paid', color: '#10b981' },
            { label: t('dashboard.pendingBookings'), value: num(attendees.filter(a => a.status === 'PENDING').length), icon: 'pending', color: '#f59e0b' },
            { label: t('organizer.attendees.totalRevenue'), value: '$' + num(attendees.filter(a => a.status === 'PAID').reduce((sum, a) => sum + (a.totalAmount || 0), 0)), icon: 'payments', color: '#06b6d4' },
          ].map((c) => (
            <div key={c.label} style={{ background: '#1e293b', border: '1px solid #334155', borderLeft: `3px solid ${c.color}`, borderRadius: 10, padding: 14 }}>
              <p style={{ fontSize: 11, color: '#64748b', textTransform: 'uppercase', letterSpacing: 0.5, margin: '0 0 4px' }}>{c.label}</p>
              <p style={{ fontSize: 20, fontWeight: 700, color: '#fff', margin: 0 }}>
                <span className="material-symbols-outlined" style={{ fontSize: 16, marginRight: 6, verticalAlign: 'middle', color: c.color }}>{c.icon}</span>
                {c.value}
              </p>
            </div>
          ))}
        </div>
      )}

      <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 10, padding: 20 }}>
        {loadingAttendees ? (
          <div style={{ color: '#94a3b8', textAlign: 'center', padding: 40 }}>{t('common.loading')}</div>
        ) : attendees.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '40px 20px' }}>
            <span className="material-symbols-outlined" style={{ fontSize: 48, color: '#475569', marginBottom: 12, display: 'block' }}>group_off</span>
            <p style={{ color: '#94a3b8', fontSize: 14 }}>{t('organizer.attendees.noAttendees')}</p>
          </div>
        ) : (
          <div style={{ overflowX: 'auto' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ borderBottom: '1px solid #334155' }}>
                  {['bookingId', 'userName', 'email', 'ticketInfo', 'totalAmount', 'status', 'createdAt'].map((key) => (
                    <th key={key} style={{ padding: '10px 14px', textAlign: 'left', fontSize: 11, color: '#64748b', textTransform: 'uppercase', letterSpacing: 0.5, fontWeight: 600 }}>
                      {t(`organizer.attendees.${key}`)}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {attendees.map((a) => (
                  <tr key={a.bookingId} style={{ borderBottom: '1px solid #1e293b' }}>
                    <td style={{ padding: '10px 14px', color: '#6366f1', fontSize: 13, fontFamily: 'monospace' }}>#{a.bookingId}</td>
                    <td style={{ padding: '10px 14px', color: '#e2e8f0', fontSize: 13 }}>{a.userName || `User #${a.userId}`}</td>
                    <td style={{ padding: '10px 14px', color: '#94a3b8', fontSize: 13 }}>{a.email || '-'}</td>
                    <td style={{ padding: '10px 14px', color: '#94a3b8', fontSize: 13 }}>{a.ticketInfo || '-'}</td>
                    <td style={{ padding: '10px 14px', color: '#10b981', fontSize: 13, fontWeight: 600 }}>${num(a.totalAmount)}</td>
                    <td style={{ padding: '10px 14px' }}>{statusBadge(a.status, t)}</td>
                    <td style={{ padding: '10px 14px', color: '#94a3b8', fontSize: 12 }}>
                      {new Date(a.createdAt).toLocaleDateString()}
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
