import { useEffect, useState, useCallback, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { eventService, bookingService, fileService } from '../services/api';
import { showToast } from '../contexts/ToastContext';
import type { EventDetailResponse } from '../types/api';
import { formatCurrency, getCategoryIcon } from '../utils/format';

export default function EventDetailPage() {
  const { t } = useTranslation();
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [event, setEvent] = useState<EventDetailResponse | null>(null);
  const [selectedTiers, setSelectedTiers] = useState<Map<number, number>>(new Map());
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [booking, setBooking] = useState(false);
  const isLoaded = useRef(false);

  const loadEvent = useCallback(async (eventId: number) => {
    setLoading(true);
    try {
      const response = await eventService.getEventById(eventId);
      if (response.data.success) {
        setEvent(response.data.data);
      }
    } catch (err) {
      console.error('[EventDetailPage] Load event error:', err);
      setError(t('messages.loadEventsFailed'));
    } finally {
      setLoading(false);
    }
  }, [t]);

  useEffect(() => {
    if (isLoaded.current) return;
    isLoaded.current = true;
    if (id) {
      loadEvent(Number(id));
    }
  }, [id, loadEvent]);

  const handleQuantityChange = (tierId: number, quantity: number) => {
    const newSelected = new Map(selectedTiers);
    if (quantity <= 0) {
      newSelected.delete(tierId);
    } else {
      newSelected.set(tierId, quantity);
    }
    setSelectedTiers(newSelected);
  };

  const handleBookTickets = async () => {
    if (!event || selectedTiers.size === 0) return;

    const items = Array.from(selectedTiers.entries()).map(
      ([ticketTierId, quantity]) => ({ ticketTierId, quantity })
    );

    setBooking(true);
    try {
      const response = await bookingService.createBooking({
        eventId: event.id,
        items,
      });
      if (response.data.success) {
        showToast('Booking created successfully', 'success');
        navigate(`/bookings/${response.data.data.id}`);
      }
    } catch (err) {
      setError('Failed to create booking');
    } finally {
      setBooking(false);
    }
  };

  const openGoogleMaps = () => {
    if (event?.location) {
      const url = `https://www.google.com/maps/search/${encodeURIComponent(event.location)}`;
      window.open(url, '_blank');
    }
  };

  const mapUrl = event?.location
    ? `https://maps.google.com/maps?q=${encodeURIComponent(event.location)}&t=m&z=14&output=embed`
    : '';

  if (loading) return <div className="loading">{t('common.loading')}</div>;
  if (!event) return <div className="error">{error || t('events.noEvents')}</div>;

  const totalPrice = Array.from(selectedTiers.entries()).reduce(
    (sum, [tierId, qty]) => {
      const tier = event.ticketTiers.find(t => t.id === tierId);
      return sum + (tier ? tier.price * qty : 0);
    },
    0
  );

  const totalTickets = Array.from(selectedTiers.values()).reduce((sum, qty) => sum + qty, 0);

  return (
    <main className="max-w-[1440px] mx-auto pt-[80px] px-gutter md:px-margin flex flex-col gap-xl lg:flex-row">
      <div className="flex-1 flex flex-col gap-xl">
        <div className="w-full h-[300px] md:h-[400px] rounded-xl overflow-hidden relative shadow-lg shadow-primary-container/10 border border-surface-container-highest">
          {event.fileId ? (
            <img alt={event.title} className="w-full h-full object-cover" src={fileService.getFileUrl(event.fileId, 'event')} />
          ) : (
            <div className="w-full h-full bg-gradient-to-br from-primary-container/20 to-primary/10 flex items-center justify-center">
              <span className="material-symbols-outlined text-primary/40" style={{ fontSize: '120px' }}>image</span>
            </div>
          )}
          <div className="absolute inset-0 bg-gradient-to-t from-background via-background/20 to-transparent"></div>
          <div className="absolute bottom-lg left-lg right-lg">
            <span className="inline-flex items-center gap-base px-sm py-xs bg-primary-container/20 text-primary-fixed border border-primary-container/30 rounded-full font-label-sm text-label-sm mb-sm backdrop-blur-sm">
              <span className="material-symbols-outlined text-[14px]" style={{ fontVariationSettings: "'FILL' 1" }}>{getCategoryIcon(event.category)}</span>
              {t(`events.eventStatus.${event.eventStatus.toLowerCase()}`)}
            </span>
            <h1 className="font-display-xl text-display-xl text-on-surface mb-xs">{event.title}</h1>
            {event.category && (
              <span className="inline-flex items-center gap-base px-sm py-xs bg-secondary-container/30 text-secondary-fixed border border-secondary-container/40 rounded-full font-label-sm text-label-sm mb-sm backdrop-blur-sm ml-sm">
                <span className="material-symbols-outlined text-[14px]">{getCategoryIcon(event.category)}</span>
                {t(`events.categoryList.${event.category.toLowerCase()}`)}
              </span>
            )}
            <p className="font-body-lg text-body-lg text-on-surface-variant flex items-center gap-xs">
              <span className="material-symbols-outlined text-[18px]">calendar_month</span>
              {new Date(event.eventDate).toLocaleDateString()} • {new Date(event.eventDate).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
            </p>
          </div>
        </div>

        <section className="bg-surface-container-low rounded-xl p-lg border border-surface-container-highest shadow-lg shadow-primary-container/5 relative overflow-hidden">
          <div className="absolute -right-20 -top-20 w-64 h-64 bg-primary-container/10 rounded-full blur-3xl pointer-events-none"></div>
          <h2 className="font-headline-md text-headline-md text-on-surface border-b border-surface-container-highest pb-sm mb-md">{t('events.aboutEvent')}</h2>
          <div className="font-body-md text-body-md text-on-surface-variant space-y-md relative z-10">
            <p>{event.description}</p>
          </div>
        </section>

        <section className="bg-surface-container-low rounded-xl p-lg border border-surface-container-highest shadow-lg shadow-primary-container/5">
          <h2 className="font-headline-md text-headline-md text-on-surface border-b border-surface-container-highest pb-sm mb-md">{t('events.location')}</h2>
          <div className="flex flex-col md:flex-row gap-lg items-start">
            <div className="flex-1 font-body-md text-body-md text-on-surface-variant flex flex-col gap-sm">
              <div className="flex items-start gap-sm">
                <span className="material-symbols-outlined text-primary mt-1" style={{ fontVariationSettings: "'FILL' 1" }}>location_on</span>
                <div>
                  <p className="text-on-surface font-semibold">{event.location}</p>
                  <p>{new Date(event.eventDate).toLocaleDateString()}</p>
                </div>
              </div>
              <button
                onClick={openGoogleMaps}
                className="text-primary hover:text-primary-fixed transition-colors text-left flex items-center gap-xs mt-xs"
              >
                <span className="material-symbols-outlined text-[18px]">directions</span>
                {t('events.getDirections')}
              </button>
            </div>
            <div className="w-full md:w-1/2 h-[200px] rounded-lg overflow-hidden border border-surface-container-highest bg-surface-container-lowest">
              <iframe
                src={mapUrl}
                width="100%"
                height="200"
                style={{ border: 0 }}
                loading="lazy"
                title="Map"
              />
            </div>
          </div>
        </section>
      </div>

      <div className="w-full lg:w-[400px] flex-shrink-0">
        <div className="sticky top-[100px] flex flex-col gap-md">
          <div className="bg-surface-container rounded-xl p-lg border border-surface-container-highest shadow-lg shadow-primary-container/10">
            <h2 className="font-headline-md text-headline-md text-on-surface mb-lg flex items-center justify-between">
              {t('events.selectTickets')}
              <span className="material-symbols-outlined text-on-surface-variant">local_activity</span>
            </h2>
            <div className="flex flex-col gap-md">
              {event.ticketTiers.map((tier) => {
                const isSelected = selectedTiers.has(tier.id);
                const quantity = selectedTiers.get(tier.id) || 0;
                const isSoldOut = tier.availableQuantity === 0;

                return (
                  <div key={tier.id} className={`group border rounded-lg p-md relative overflow-hidden transition-colors ${
                    isSoldOut
                      ? 'border-surface-container-highest bg-surface-container-low opacity-60'
                      : isSelected
                      ? 'border-outline-variant bg-surface-container-low'
                      : 'border-surface-container-highest bg-surface-container-low hover:bg-surface-container-highest'
                  }`}>
                    <div className="absolute left-0 top-0 bottom-0 w-1 bg-surface-container-highest group-hover:bg-primary transition-colors"></div>
                    <div className="flex justify-between items-start mb-sm">
                      <div>
                        <h3 className="font-label-md text-label-md text-on-surface">{tier.tierName}</h3>
                        <p className="font-body-sm text-body-sm text-on-surface-variant">{t('events.generalAccess')}</p>
                      </div>
                      <div className="text-right">
                        <p className="font-headline-md text-headline-md text-primary">{formatCurrency(tier.price, event.currency)}</p>
                        {isSoldOut && (
                          <span className="inline-block px-2 py-1 bg-error-container/20 text-error rounded-sm font-label-sm text-label-sm mt-1">
                            {t('events.soldOut')}
                          </span>
                        )}
                      </div>
                    </div>
                    <div className="flex items-center justify-between mt-sm pt-sm border-t border-surface-container-highest">
                      <span className="font-label-sm text-label-sm text-on-surface-variant">{t('events.quantity')}</span>
                      <div className="flex items-center gap-sm bg-surface rounded border border-outline-variant">
                        <button
                          className="p-1 hover:text-primary transition-colors disabled:opacity-50"
                          onClick={() => handleQuantityChange(tier.id, Math.max(0, quantity - 1))}
                          disabled={quantity === 0 || isSoldOut}
                        >
                          <span className="material-symbols-outlined text-[16px]">remove</span>
                        </button>
                        <span className="font-body-md text-body-md text-on-surface w-6 text-center">{quantity}</span>
                        <button
                          className="p-1 hover:text-primary transition-colors disabled:opacity-50"
                          onClick={() => handleQuantityChange(tier.id, quantity + 1)}
                          disabled={quantity >= tier.availableQuantity || isSoldOut}
                        >
                          <span className="material-symbols-outlined text-[16px]">add</span>
                        </button>
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>

            <div className="mt-lg pt-md border-t border-surface-container-highest">
              <div className="flex justify-between items-center mb-md">
                <span className="font-body-md text-body-md text-on-surface-variant">{t('events.total', { count: totalTickets })}</span>
                <span className="font-headline-md text-headline-md text-on-surface">{formatCurrency(totalPrice, event.currency)}</span>
              </div>
              <button
                onClick={handleBookTickets}
                disabled={selectedTiers.size === 0 || booking}
                className="w-full bg-primary-container hover:bg-primary-container/90 active:bg-primary-container/80 text-on-primary-container font-label-md text-label-md py-sm px-lg rounded-lg transition-colors flex justify-center items-center gap-xs disabled:opacity-60 disabled:cursor-not-allowed"
              >
                {booking ? t('common.loading') : t('events.proceedToCheckout')}
                <span className="material-symbols-outlined text-[18px]">arrow_forward</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </main>
  );
}
