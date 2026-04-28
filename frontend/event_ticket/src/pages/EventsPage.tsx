import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { eventService } from '../services/api';
import type { EventResponse } from '../types/api';

export default function EventsPage() {
  const { t } = useTranslation();
  const [events, setEvents] = useState<EventResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadEvents = async () => {
    setLoading(true);
    try {
      const response = await eventService.getEvents({ size: 20 });
      console.log('Events response:', response);
      if (response.data.success) {
        setEvents(response.data.data?.content || []);
      } else {
        setError(response.data.message || t('messages.loadEventsFailed'));
      }
    } catch (err) {
      console.error('Load events error:', err);
      setError(t('messages.loadEventsFailed'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadEvents();
  }, []);

  if (loading) return <div className="loading">{t('common.loading')}</div>;
  if (error) return <div className="error">{error}</div>;

  return (
    <div className="events-page min-h-screen flex flex-col">
      {/* Hero Search Section */}
      <section className="relative w-full py-xl flex flex-col items-center justify-center overflow-hidden border-b border-surface-variant">
        <div className="absolute inset-0 z-0 opacity-10"></div>
        <div className="relative z-10 w-full max-w-[1440px] px-gutter mx-auto text-center flex flex-col items-center">
          <h1 className="font-display-xl text-display-xl text-white mb-sm">{t('events.title')}</h1>
          <p className="font-body-lg text-body-lg text-on-surface-variant mb-xl max-w-2xl">{t('auth.loginTitle')}</p>

          {/* Main Search Bar */}
          <div className="w-full max-w-4xl bg-surface-container-high rounded-lg p-sm shadow-[0_10px_40px_-10px_rgba(46,91,255,0.15)] border border-surface-variant flex flex-col md:flex-row gap-sm items-center">
            <div className="flex-1 w-full relative flex items-center border-b md:border-b-0 md:border-r border-outline-variant/30 pb-sm md:pb-0 md:pr-sm">
              <span className="material-symbols-outlined text-outline ml-sm mr-xs">search</span>
              <input className="w-full bg-transparent border-none text-on-surface focus:ring-0 placeholder:text-outline font-body-md text-body-md" placeholder={t('form.searchPlaceholder')} type="text"/>
            </div>
            <div className="flex-1 w-full relative flex items-center border-b md:border-b-0 md:border-r border-outline-variant/30 pb-sm md:pb-0 md:pr-sm">
              <span className="material-symbols-outlined text-outline ml-sm mr-xs">location_on</span>
              <input className="w-full bg-transparent border-none text-on-surface focus:ring-0 placeholder:text-outline font-body-md text-body-md" placeholder={t('events.location')} type="text"/>
            </div>
            <button className="w-full md:w-auto bg-primary-container text-on-primary-container font-label-md text-label-md px-lg py-sm rounded-md hover:bg-primary hover:text-on-primary transition-colors whitespace-nowrap active:scale-95 duration-150 flex items-center justify-center gap-xs">
              {t('common.search')}
              <span className="material-symbols-outlined text-[18px]">arrow_forward</span>
            </button>
          </div>
        </div>
      </section>

      {/* Events Grid */}
      <div className="max-w-[1440px] mx-auto px-gutter py-xl w-full flex-1">
        <div className="flex justify-between items-center mb-md">
          <h2 className="font-headline-md text-headline-md text-on-surface">
            {events.length === 0 ? t('events.noEvents') : t('events.title')}
          </h2>
          <div className="flex items-center gap-sm">
            <span className="font-body-sm text-body-sm text-outline hidden sm:inline">Sort by:</span>
            <select className="bg-surface-container border border-outline-variant rounded-md py-xs px-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary font-body-sm text-body-sm hidden sm:block">
              <option>Relevance</option>
              <option>Date (Soonest)</option>
              <option>Price (Low to High)</option>
            </select>
          </div>
        </div>

        {/* Grid */}
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-md">
          {events.map((event) => (
            <Link key={event.id} to={`/events/${event.id}`}>
              <div className="bg-[#1A1C2E] border border-surface-variant rounded-lg overflow-hidden hover:-translate-y-1 hover:shadow-[0_10px_30px_-10px_rgba(46,91,255,0.15)] transition-all duration-300 group flex flex-col h-full">
                <div className="relative h-48 overflow-hidden bg-surface-container">
                  <div className="absolute top-sm right-sm bg-surface-container-lowest/80 backdrop-blur-sm px-2 py-1 rounded border border-surface-variant z-10">
                    <span className="font-label-sm text-label-sm text-primary uppercase">{t(`events.eventStatus.${event.eventStatus.toLowerCase()}`)}</span>
                  </div>
                  {event.fileId ? (
                    <img alt={event.title} className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" src={`/api/v1/files/${event.fileId}`} />
                  ) : (
                    <div className="w-full h-full bg-gradient-to-br from-primary-container/20 to-primary/10 flex items-center justify-center">
                      <span className="material-symbols-outlined text-primary/40" style={{ fontSize: '64px' }}>image</span>
                    </div>
                  )}
                </div>
                <div className="p-md flex flex-col flex-1">
                  <div className="flex justify-between items-start mb-xs gap-sm">
                    <h3 className="font-headline-md text-body-lg text-on-surface line-clamp-2 leading-tight">{event.title}</h3>
                  </div>
                  <div className="space-y-base mb-md flex-1">
                    <div className="flex items-center gap-xs text-outline">
                      <span className="material-symbols-outlined text-[16px]">calendar_month</span>
                      <span className="font-body-sm text-body-sm">{new Date(event.eventDate).toLocaleDateString()}</span>
                    </div>
                    <div className="flex items-center gap-xs text-outline">
                      <span className="material-symbols-outlined text-[16px]">location_on</span>
                      <span className="font-body-sm text-body-sm truncate">{event.location}</span>
                    </div>
                  </div>
                  <div className="flex items-end justify-between mt-auto pt-md border-t border-surface-variant/50">
                    <div>
                      <span className="font-label-sm text-label-sm text-outline block mb-base">{t('events.from')}</span>
                      <span className="font-headline-md text-[20px] text-white">${event.price ? event.price.toFixed(2) : '0.00'}</span>
                    </div>
                    <button className="bg-primary-container text-on-primary-container font-label-md text-label-md px-sm py-2 rounded-md hover:bg-primary hover:text-on-primary transition-colors active:scale-95 duration-150">
                      {t('common.viewDetails')}
                    </button>
                  </div>
                </div>
              </div>
            </Link>
          ))}
        </div>

        {events.length === 0 && (
          <div className="text-center py-xl text-on-surface-variant">
            <span className="material-symbols-outlined text-[64px] text-outline/20 mb-md block">event</span>
            <p className="font-body-lg text-body-lg">{t('events.noEvents')}</p>
          </div>
        )}
      </div>
    </div>
  );
}