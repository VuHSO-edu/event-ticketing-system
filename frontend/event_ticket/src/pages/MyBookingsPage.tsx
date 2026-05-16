import { useEffect, useState, useCallback, useRef } from 'react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { bookingService } from '../services/api';
import type { BookingSummaryResponse } from '../types/api';
import { formatCurrency } from '../utils/format';

export default function MyBookingsPage() {
  const { t } = useTranslation();
  const [bookings, setBookings] = useState<BookingSummaryResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [cancellingId, setCancellingId] = useState<number | null>(null);

  const isLoaded = useRef(false);

  const loadBookings = useCallback(async () => {
    console.log('[MyBookingsPage] Calling getMyBookings API...');
    setLoading(true);
    try {
      const response = await bookingService.getMyBookings();
      console.log('[MyBookingsPage] getMyBookings response:', response);
      if (response.data.success) {
        setBookings(response.data.data);
      }
    } catch (err) {
      console.error('[MyBookingsPage] Load bookings error:', err);
      setError(t('messages.loadBookingsFailed'));
    } finally {
      setLoading(false);
    }
  }, [t]);

  const handleCancel = async (id: number) => {
    if (!confirm(t('messages.confirmDelete'))) return;
    setCancellingId(id);
    try {
      await bookingService.cancelBooking(id);
      const response = await bookingService.getMyBookings();
      if (response.data.success) {
        setBookings(response.data.data);
      }
    } catch (err) {
      setError(t('messages.cancelBookingFailed'));
    } finally {
      setCancellingId(null);
    }
  };

  useEffect(() => {
    if (isLoaded.current) return;
    isLoaded.current = true;
    console.log('[MyBookingsPage] Mounting, loading bookings...');
    loadBookings();
  }, [loadBookings]);

  if (loading) return <div className="loading">{t('common.loading')}</div>;

  const totalBookings = bookings.length;
  const upcomingBookings = bookings.filter(b => b.status === 'PAID').length;
  const pendingPayments = bookings.filter(b => b.status === 'PENDING').length;

  return (
    <div className="flex-1 overflow-y-auto p-6 lg:p-10">
      {/* Page Header */}
      <div className="flex flex-col md:flex-row justify-between items-start md:items-end mb-8 gap-4">
        <div>
          <h1 className="font-headline-lg text-headline-lg text-white mb-2">{t('bookings.title')}</h1>
          <p className="font-body-md text-body-md text-on-surface-variant">{t('bookings.manageBookings')}</p>
        </div>
        {/* Filter / Actions */}
        <div className="flex gap-3">
          <div className="relative">
            <select className="appearance-none bg-surface-container border border-outline-variant text-on-surface rounded-DEFAULT py-2 pl-4 pr-10 font-label-md text-label-md focus:border-primary focus:ring-1 focus:ring-primary transition-colors cursor-pointer">
              <option>{t('form.allStatuses')}</option>
              <option>{t('bookings.status.pending')}</option>
              <option>{t('bookings.status.paid')}</option>
              <option>{t('bookings.status.cancelled')}</option>
            </select>
            <span className="material-symbols-outlined absolute right-3 top-1/2 -translate-y-1/2 text-outline pointer-events-none text-sm">expand_more</span>
          </div>
        </div>
      </div>

      {/* Dashboard Grid (Summary Cards) */}
      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6 mb-8">
        {/* Summary Card 1 */}
        <div className="bg-[#1A1C2E] border border-slate-800 rounded-lg p-6 relative overflow-hidden group">
          <div className="absolute -right-6 -top-6 text-primary/5 group-hover:text-primary/10 transition-colors pointer-events-none">
            <span className="material-symbols-outlined" style={{ fontSize: '120px' }}>confirmation_number</span>
          </div>
          <p className="font-label-sm text-label-sm text-on-surface-variant mb-1 uppercase tracking-wider">{t('bookings.totalBookings')}</p>
          <h3 className="font-headline-lg text-headline-lg text-white">{totalBookings}</h3>
        </div>
        {/* Summary Card 2 */}
        <div className="bg-[#1A1C2E] border border-slate-800 rounded-lg p-6 relative overflow-hidden group">
          <div className="absolute -right-6 -top-6 text-primary/5 group-hover:text-primary/10 transition-colors pointer-events-none">
            <span className="material-symbols-outlined" style={{ fontSize: '120px' }}>event</span>
          </div>
          <p className="font-label-sm text-label-sm text-on-surface-variant mb-1 uppercase tracking-wider">{t('bookings.upcomingEvents')}</p>
          <h3 className="font-headline-lg text-headline-lg text-white">{upcomingBookings}</h3>
        </div>
        {/* Summary Card 3 */}
        <div className="bg-[#1A1C2E] border border-slate-800 rounded-lg p-6 relative overflow-hidden group">
          <div className="absolute -right-6 -top-6 text-primary/5 group-hover:text-primary/10 transition-colors pointer-events-none">
            <span className="material-symbols-outlined" style={{ fontSize: '120px' }}>payments</span>
          </div>
          <p className="font-label-sm text-label-sm text-on-surface-variant mb-1 uppercase tracking-wider">{t('bookings.pendingPayments')}</p>
          <h3 className="font-headline-lg text-headline-lg text-white">{pendingPayments}</h3>
        </div>
      </div>

      {error && (
        <div className="bg-error/20 border border-error/30 text-error px-md py-sm rounded-lg font-body-sm mb-md">
          {error}
        </div>
      )}

      {/* Data Table Section */}
      <div className="bg-[#1A1C2E] border border-slate-800 rounded-lg overflow-hidden shadow-[0_10px_20px_rgba(18,74,240,0.05)]">
        {/* Table Header */}
        <div className="p-6 border-b border-slate-800 flex justify-between items-center bg-[#151724]">
          <h3 className="font-headline-md text-headline-md text-white">{t('bookings.title')}</h3>
          <div className="relative hidden sm:block">
            <span className="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-outline text-sm">search</span>
            <input className="bg-surface border border-outline-variant text-on-surface rounded-DEFAULT py-2 pl-9 pr-4 font-body-sm text-body-sm focus:border-primary focus:ring-1 focus:ring-primary transition-colors w-64 placeholder:text-outline" placeholder={t('form.searchPlaceholder')} type="text"/>
          </div>
        </div>

        {/* Table */}
        {bookings.length === 0 ? (
          <div className="p-8 text-center text-on-surface-variant">
            <span className="material-symbols-outlined text-[64px] text-outline/20 mb-md block">receipt_long</span>
            <p className="font-body-lg text-body-lg">{t('bookings.noBookings')}</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-slate-800 font-label-md text-label-md text-on-surface-variant bg-[#1A1C2E]">
                  <th className="py-4 px-6 font-medium">{t('bookings.bookingId')}</th>
                  <th className="py-4 px-6 font-medium">{t('bookings.createdAt')}</th>
                  <th className="py-4 px-6 font-medium">{t('bookings.totalAmount')}</th>
                  <th className="py-4 px-6 font-medium">{t('common.status')}</th>
                  <th className="py-4 px-6 font-medium text-right">{t('common.actions')}</th>
                </tr>
              </thead>
              <tbody className="font-body-sm text-body-sm divide-y divide-slate-800/50">
                {bookings.map((booking) => (
                  <tr key={booking.id} className="group hover:bg-[#151724] transition-colors relative">
                    <td className="py-4 px-6 relative">
                      <div className="absolute left-0 top-0 bottom-0 w-1 bg-primary scale-y-0 group-hover:scale-y-100 transition-transform origin-center"></div>
                      <div className="flex items-center gap-3">
                        <span className="font-medium text-white">{t('bookings.bookingId')}{booking.id}</span>
                      </div>
                    </td>
                    <td className="py-4 px-6 text-on-surface-variant">
                      {new Date(booking.createdAt).toLocaleDateString()}
                    </td>
                    <td className="py-4 px-6 font-medium text-white">
                      {formatCurrency(booking.totalAmount)}
                    </td>
                    <td className="py-4 px-6">
                      <span className={`inline-flex items-center px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider border ${
                        booking.status === 'PAID'
                          ? 'bg-emerald-500/10 text-emerald-400 border-emerald-500/20'
                          : booking.status === 'PENDING'
                          ? 'bg-amber-500/10 text-amber-400 border-amber-500/20'
                          : 'bg-slate-500/10 text-slate-400 border-slate-500/20'
                      }`}>
                        {t(`bookings.status.${booking.status.toLowerCase()}`)}
                      </span>
                    </td>
                    <td className="py-4 px-6 text-right space-x-2">
                      {booking.status === 'PENDING' && (
                        <>
                          <button
                            onClick={() => handleCancel(booking.id)}
                            disabled={cancellingId === booking.id}
                            className="text-on-surface-variant hover:text-error font-label-md text-label-md transition-colors px-3 py-1.5 rounded-DEFAULT disabled:opacity-50 disabled:cursor-not-allowed"
                          >
                            {cancellingId === booking.id ? t('bookings.cancelling') : t('bookings.cancelBooking')}
                          </button>
                        </>
                      )}
                      <Link to={`/bookings/${booking.id}`} className="text-primary hover:text-white font-label-md text-label-md transition-colors px-3 py-1.5 border border-primary/30 rounded-DEFAULT hover:bg-primary/10 inline-block">
                        {t('common.viewDetails')}
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {/* Pagination */}
        {bookings.length > 0 && (
          <div className="p-4 border-t border-slate-800 bg-[#151724] flex justify-between items-center">
            <span className="font-body-sm text-body-sm text-on-surface-variant">Showing {bookings.length} entries</span>
          </div>
        )}
      </div>
    </div>
  );
}