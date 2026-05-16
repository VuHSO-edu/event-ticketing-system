import { useEffect, useState, useCallback, useRef } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { bookingService } from '../services/api';
import type { BookingResponse } from '../types/api';
import { formatCurrency } from '../utils/format';

export default function BookingDetailPage() {
  const { t } = useTranslation();
  const { id } = useParams<{ id: string }>();
  const [booking, setBooking] = useState<BookingResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const isLoaded = useRef(false);

  const loadBooking = useCallback(async (bookingId: number) => {
    console.log('[BookingDetailPage] Calling getBookingById API for booking:', bookingId);
    setLoading(true);
    try {
      const response = await bookingService.getBookingById(bookingId);
      console.log('[BookingDetailPage] getBookingById response:', response);
      if (response.data.success) {
        setBooking(response.data.data);
      }
    } catch (err) {
      console.error('[BookingDetailPage] Load booking error:', err);
      setError(t('messages.loadBookingsFailed'));
    } finally {
      setLoading(false);
    }
  }, [t]);

  useEffect(() => {
    if (isLoaded.current) return;
    isLoaded.current = true;
    if (id) {
      console.log('[BookingDetailPage] Mounting, loading booking:', id);
      loadBooking(Number(id));
    }
  }, [id, loadBooking]);

  const handlePayment = async () => {
    if (!booking) return;

    try {
      await bookingService.confirmPayment(booking.id, {
        transactionId: 'TXN-' + Date.now(),
      });
      loadBooking(booking.id);
    } catch (err) {
      setError('Payment failed');
    }
  };

  if (loading) return <div className="loading">{t('common.loading')}</div>;
  if (!booking) return <div className="error">{error || t('bookings.noBookings')}</div>;

  return (
    <div className="max-w-2xl mx-auto pt-xl pb-margin px-gutter">
      <div className="flex items-center gap-md mb-xl">
        <Link to="/bookings" className="flex items-center gap-xs text-on-surface-variant hover:text-primary transition-colors">
          <span className="material-symbols-outlined text-[20px]" style={{ fontVariationSettings: "'FILL' 1" }}>arrow_back</span>
          <span className="font-label-md text-label-md">{t('common.back')}</span>
        </Link>
      </div>

      <div className="bg-surface-container-low rounded-xl p-lg border border-surface-container-highest shadow-lg shadow-primary-container/5 mb-lg">
        <div className="flex justify-between items-start mb-md">
          <div>
            <h1 className="font-display-xl text-display-xl text-on-surface">{t('bookings.bookingId')}{booking.id}</h1>
            <p className="font-body-md text-on-surface-variant mt-xs">{t('bookings.createdAt')}: {new Date(booking.createdAt).toLocaleDateString()}</p>
          </div>
          <span className={`inline-flex items-center px-md py-xs rounded-full text-label-sm font-label-sm border ${
            booking.status === 'PENDING'
              ? 'bg-secondary-container/20 text-secondary border-secondary-container/30'
              : booking.status === 'PAID'
              ? 'bg-emerald-500/20 text-emerald-400 border-emerald-500/20'
              : booking.status === 'CANCELLED'
              ? 'bg-error/20 text-error border-error/30'
              : 'bg-slate-500/20 text-slate-400 border-slate-500/20'
          }`}>
            {t(`bookings.status.${booking.status.toLowerCase()}`)}
          </span>
        </div>

        <div className="grid grid-cols-2 gap-md border-t border-surface-variant pt-md">
          <div>
            <p className="font-label-sm text-label-sm text-on-surface-variant uppercase tracking-wider mb-xs">{t('bookings.totalAmount')}</p>
            <p className="font-display-xl text-display-xl text-on-surface">{formatCurrency(booking.totalAmount)}</p>
          </div>
          <div>
            <p className="font-label-sm text-label-sm text-on-surface-variant uppercase tracking-wider mb-xs">{t('common.status')}</p>
            <p className="font-headline-md text-headline-md text-on-surface">{t(`bookings.status.${booking.status.toLowerCase()}`)}</p>
          </div>
        </div>

        {booking.expiresAt && (
          <div className="mt-md pt-md border-t border-surface-variant">
            <p className="font-label-sm text-label-sm text-on-surface-variant uppercase tracking-wider mb-xs">Expires</p>
            <p className="font-body-md text-body-md text-on-surface">{new Date(booking.expiresAt).toLocaleString()}</p>
          </div>
        )}
      </div>

      {/* Tickets Section */}
      <div className="bg-surface-container-low rounded-xl p-lg border border-surface-container-highest shadow-lg shadow-primary-container/5 mb-lg">
        <h2 className="font-headline-md text-headline-md text-on-surface mb-md flex items-center gap-xs">
          <span className="material-symbols-outlined">confirmation_number</span>
          Tickets
        </h2>

        <div className="space-y-md">
          {booking.items.map((item, index) => (
            <div key={item.id || index} className="bg-surface-container rounded-lg p-md border border-surface-variant hover:border-primary transition-colors">
              <div className="flex justify-between items-center">
                <div>
                  <h3 className="font-label-md text-label-md text-on-surface mb-base">Ticket #{item.id}</h3>
                  <p className="font-body-sm text-body-sm text-on-surface-variant mb-sm">Tier ID: {item.ticketTierId}</p>
                  <p className="font-body-sm text-body-sm text-on-surface-variant">Quantity: x{item.quantity}</p>
                </div>
                <div className="text-right">
                  <p className="font-body-sm text-body-sm text-on-surface-variant mb-base">Subtotal</p>
                  <p className="font-headline-md text-headline-md text-primary">{formatCurrency(item.subtotal)}</p>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Actions */}
      {booking.status === 'PENDING' && (
        <div className="bg-primary-container/10 border border-primary-container/30 rounded-xl p-lg">
          <p className="font-body-md text-body-md text-on-surface mb-md">This booking is pending payment. Complete the payment to confirm your tickets.</p>
          <button
            onClick={handlePayment}
            className="w-full bg-primary-container hover:bg-primary-container/90 active:bg-primary-container/80 text-on-primary-container font-label-md text-label-md py-sm px-lg rounded-lg transition-colors flex justify-center items-center gap-xs"
          >
            <span className="material-symbols-outlined">payments</span>
            {t('bookings.payNow')}
          </button>
        </div>
      )}

      {booking.status === 'PAID' && (
        <div className="bg-emerald-500/10 border border-emerald-500/30 rounded-xl p-lg">
          <div className="flex items-start gap-md">
            <span className="material-symbols-outlined text-emerald-400 text-[24px]" style={{ fontVariationSettings: "'FILL' 1" }}>check_circle</span>
            <div>
              <h3 className="font-headline-md text-headline-md text-emerald-400 mb-xs">Payment Confirmed</h3>
              <p className="font-body-md text-body-md text-on-surface-variant">Your booking is confirmed. Check your email for ticket details and instructions.</p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}