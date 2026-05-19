import { useEffect, useState, useRef, useCallback } from 'react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { eventService, fileService } from '../services/api';
import { EventStatus, PublishStatus } from '../types/api';
import type { EventResponse } from '../types/api';
import AddressInput from '../components/AddressInput';
import { showToast } from '../contexts/ToastContext';
import { useAuthStore } from '../stores/authStore';

interface CreateEventForm {
  title: string;
  description: string;
  location: string;
  eventDate: string;
  eventStatus: EventStatus;
  publishAt: string;
  publishStatus: PublishStatus;
  category: string;
  currency: string;
  fileId: number | null;
}

interface TierForm {
  id?: number;
  tierName: string;
  price: number;
  totalQuantity: number;
}

interface ImagePreviewState {
  localUrl: string | null;
  file: File | null;
}

export default function AdminEventsPage() {
  const { t } = useTranslation();
  const user = useAuthStore((state) => state.user);
  const role = user?.role;
  const dashboardUrl = role === 'ORGANIZER' ? '/organizer/dashboard' : '/admin/dashboard';
  const [events, setEvents] = useState<EventResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [editingEvent, setEditingEvent] = useState<EventResponse | null>(null);
  const [form, setForm] = useState<CreateEventForm>({
    title: '',
    description: '',
    location: '',
    eventDate: '',
    eventStatus: EventStatus.DRAFT,
    publishAt: '',
    publishStatus: PublishStatus.PUBLISHED,
    category: '',
    currency: 'USD',
    fileId: null,
  });
  const [saving, setSaving] = useState(false);
  const [isScheduling, setIsScheduling] = useState(false);
  const [uploadingImage, setUploadingImage] = useState(false);
  const [imagePreview, setImagePreview] = useState<ImagePreviewState>({ localUrl: null, file: null });
  const [tiers, setTiers] = useState<TierForm[]>([]);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const isLoaded = useRef(false);

  const loadEvents = useCallback(async () => {
    console.log('[AdminEventsPage] Calling getEvents API...');
    setLoading(true);
    try {
      const response = await eventService.getEvents({ size: 100 });
      console.log('[AdminEventsPage] getEvents response:', response);
      if (response.data.success) {
        setEvents(response.data.data.content);
      }
    } catch (err) {
      console.error('[AdminEventsPage] Load events error:', err);
      setError(t('messages.loadEventsFailed'));
    } finally {
      setLoading(false);
    }
  }, [t]);

  useEffect(() => {
    if (isLoaded.current) return;
    isLoaded.current = true;
    console.log('[AdminEventsPage] Mounting, loading events...');
    loadEvents();
  }, [loadEvents]);

  const handleImageUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    const localUrl = URL.createObjectURL(file);
    setImagePreview({ localUrl, file });
    setForm(prev => ({ ...prev, fileId: null }));
  };

  const handleRemoveImage = () => {
    if (imagePreview.localUrl) {
      URL.revokeObjectURL(imagePreview.localUrl);
    }
    setImagePreview({ localUrl: null, file: null });
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
    }
  };

  const handleSubmit = async (publishNow: boolean) => {
    const isScheduled = !publishNow;

    if (isScheduled && !form.publishAt) {
      setIsScheduling(true);
      return;
    }

    setSaving(true);
    try {
      let finalFileId: number | undefined = form.fileId || undefined;

      if (imagePreview.file) {
        setUploadingImage(true);
        const uploadRes = await fileService.upload(imagePreview.file);
        if (uploadRes.data.id) {
          finalFileId = uploadRes.data.id;
        }
        setUploadingImage(false);
      }

      const payload: Record<string, unknown> = {
        title: form.title,
        description: form.description,
        location: form.location,
        eventDate: new Date(form.eventDate).toISOString(),
        eventStatus: publishNow ? EventStatus.PUBLISHED : EventStatus.DRAFT,
        fileId: finalFileId,
      };
      if (isScheduled) {
        payload.publishAt = new Date(form.publishAt).toISOString();
        payload.publishStatus = PublishStatus.SCHEDULED;
      } else {
        payload.publishStatus = PublishStatus.PUBLISHED;
      }
      if (form.category) {
        payload.category = form.category;
      }
      if (form.currency) {
        payload.currency = form.currency;
      }

      let eventId = editingEvent?.id;
      if (editingEvent) {
        await eventService.updateEvent(editingEvent.id, payload);
        showToast('Event updated successfully', 'success');
      } else {
        const createRes = await eventService.createEvent(payload);
        if (createRes.data.success) {
          eventId = createRes.data.data.id;
        }
        showToast('Event created successfully', 'success');
      }

      const validTiers = tiers.filter(
        t => t.tierName.trim() !== '' && Number(t.price) > 0 && Number(t.totalQuantity) >= 1
      );

      if (eventId && validTiers.length > 0) {
        const tierPayload = validTiers.map(t => ({
          tierName: t.tierName.trim(),
          price: Number(t.price),
          totalQuantity: Number(t.totalQuantity),
        }));
        await eventService.addTicketTiers(eventId, tierPayload);
      }

      handleRemoveImage();
      setTiers([]);
      setIsScheduling(false);
      setShowModal(false);
      setEditingEvent(null);
      setForm({ title: '', description: '', location: '', eventDate: '', eventStatus: EventStatus.DRAFT, publishAt: '', publishStatus: PublishStatus.PUBLISHED, category: '', currency: 'USD', fileId: null });
      loadEvents();
    } catch (err) {
      console.error('[AdminEventsPage] Error:', err);
      setError(editingEvent ? t('messages.updateEventFailed') : t('messages.createEventFailed'));
    } finally {
      setSaving(false);
      setUploadingImage(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm(t('messages.confirmDelete'))) return;
    try {
      await eventService.deleteEvent(id);
      showToast('Event deleted successfully', 'success');
      loadEvents();
    } catch (err) {
      setError(t('messages.deleteEventFailed'));
    }
  };

  const addTier = () => {
    setTiers([...tiers, { tierName: '', price: 0, totalQuantity: 0 }]);
  };

  const updateTier = (index: number, field: keyof TierForm, value: string | number) => {
    setTiers(tiers.map((t, i) => i === index ? { ...t, [field]: value } : t));
  };

  const removeTier = (index: number) => {
    setTiers(tiers.filter((_, i) => i !== index));
  };

const openCreateModal = () => {
    setEditingEvent(null);
    if (imagePreview.localUrl) {
      URL.revokeObjectURL(imagePreview.localUrl);
    }
    setImagePreview({ localUrl: null, file: null });
    setIsScheduling(false);
    setForm({ title: '', description: '', location: '', eventDate: '', eventStatus: EventStatus.DRAFT, publishAt: '', publishStatus: PublishStatus.PUBLISHED, category: '', currency: 'USD', fileId: null });
    setTiers([]);
    setShowModal(true);
  };

  const handleEdit = (event: EventResponse) => {
    if (imagePreview.localUrl) {
      URL.revokeObjectURL(imagePreview.localUrl);
    }
    setImagePreview({ localUrl: null, file: null });
    setEditingEvent(event);
    setForm({
      title: event.title,
      description: event.description,
      location: event.location,
      eventDate: event.eventDate.slice(0, 16),
      eventStatus: event.eventStatus,
      publishAt: event.publishAt ? event.publishAt.slice(0, 16) : '',
      publishStatus: event.publishStatus || PublishStatus.PUBLISHED,
      category: event.category || '',
      currency: event.currency || 'USD',
      fileId: event.fileId || null,
    });
    setTiers([]);
    setShowModal(true);
  };

  if (loading) return <div className="loading">{t('common.loading')}</div>;

  return (
    <div className="min-h-screen flex flex-col">
      {/* Page Header */}
      <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4 pt-xl px-gutter lg:px-margin">
        <div>
          <Link
            to={dashboardUrl}
            className="inline-flex items-center gap-1.5 text-on-surface-variant hover:text-primary font-label-sm text-label-sm mb-2 transition-colors"
          >
            <span className="material-symbols-outlined text-[16px]">arrow_back</span>
            {t('dashboard.backToDashboard')}
          </Link>
          <h1 className="font-headline-lg text-headline-lg text-white mb-2">{t('events.manageEvents')}</h1>
          <p className="font-body-md text-body-md text-on-surface-variant">{t('events.createEvent')}, {t('events.editEvent')}, and manage your events.</p>
        </div>
        <button
          onClick={openCreateModal}
          className="bg-primary-container text-on-primary-container hover:bg-primary-container/90 font-label-md text-label-md px-lg py-sm rounded-lg transition-colors flex items-center gap-xs whitespace-nowrap"
        >
          <span className="material-symbols-outlined text-[20px]">add</span>
          {t('events.createEvent')}
        </button>
      </div>

      {error && (
        <div className="mx-lg mb-lg bg-error/20 border border-error/30 text-error px-md py-sm rounded-lg font-body-sm">
          {error}
        </div>
      )}

      {/* Events Table */}
      <div className="mx-gutter lg:mx-margin flex-1 bg-[#1A1C2E] border border-slate-800 rounded-lg overflow-hidden shadow-[0_10px_20px_rgba(18,74,240,0.05)]">
        <div className="p-6 border-b border-slate-800 bg-[#151724]">
          <h3 className="font-headline-md text-headline-md text-white">{t('events.manageEvents')}</h3>
        </div>

        {events.length === 0 ? (
          <div className="p-8 text-center text-on-surface-variant">
            <span className="material-symbols-outlined text-[64px] text-outline/20 mb-md block">event</span>
            <p className="font-body-lg text-body-lg">{t('events.noEvents')}</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-slate-800 font-label-md text-label-md text-on-surface-variant bg-[#1A1C2E]">
                  <th className="py-4 px-6 font-medium">{t('form.title')}</th>
                  <th className="py-4 px-6 font-medium hidden sm:table-cell">{t('events.location')}</th>
                  <th className="py-4 px-6 font-medium hidden sm:table-cell">{t('events.date')}</th>
                  <th className="py-4 px-6 font-medium">{t('form.eventStatus')}</th>
                  <th className="py-4 px-6 font-medium text-right">{t('common.actions')}</th>
                </tr>
              </thead>
              <tbody className="font-body-sm text-body-sm divide-y divide-slate-800/50">
                {events.map((event) => (
                  <tr key={event.id} className="group hover:bg-[#151724] transition-colors relative">
                    <td className="py-4 px-6 relative">
                      <div className="absolute left-0 top-0 bottom-0 w-1 bg-primary scale-y-0 group-hover:scale-y-100 transition-transform origin-center"></div>
                      <div className="flex items-center gap-md">
                        {event.fileId && (
                          <img
                            src={fileService.getFileUrl(event.fileId)}
                            alt={event.title}
                            className="w-10 h-10 rounded-lg object-cover"
                          />
                        )}
                        <div>
                          <span className="font-medium text-white">{event.title}</span>
                          <p className="font-body-sm text-on-surface-variant sm:hidden">
                            {new Date(event.eventDate).toLocaleDateString()}
                          </p>
                        </div>
                      </div>
                    </td>
                    <td className="py-4 px-6 text-on-surface-variant hidden sm:table-cell">{event.location}</td>
                    <td className="py-4 px-6 text-on-surface-variant hidden sm:table-cell">
                      {new Date(event.eventDate).toLocaleDateString()}
                    </td>
                    <td className="py-4 px-6">
                      <span className={`inline-flex items-center px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider border ${
                        event.eventStatus === 'PUBLISHED'
                          ? 'bg-emerald-500/10 text-emerald-400 border-emerald-500/20'
                          : event.eventStatus === 'DRAFT'
                          ? 'bg-amber-500/10 text-amber-400 border-amber-500/20'
                          : event.eventStatus === 'CANCELLED'
                          ? 'bg-error/10 text-error border-error/20'
                          : 'bg-slate-500/10 text-slate-400 border-slate-500/20'
                      }`}>
                        {t(`events.eventStatus.${event.eventStatus.toLowerCase()}`)}
                      </span>
                    </td>
                    <td className="py-4 px-6 text-right space-x-2">
                      <button
                        onClick={() => handleEdit(event)}
                        className="text-primary hover:text-white font-label-md text-label-md transition-colors px-3 py-1.5 border border-primary/30 rounded-DEFAULT hover:bg-primary/10 inline-block"
                      >
                        {t('common.edit')}
                      </button>
                      <button
                        onClick={() => handleDelete(event.id)}
                        className="text-error hover:text-white font-label-md text-label-md transition-colors px-3 py-1.5 border border-error/30 rounded-DEFAULT hover:bg-error/10 inline-block"
                      >
                        {t('common.delete')}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black/80 flex items-center justify-center z-50 p-4">
          <div className="bg-surface-container-low rounded-xl border border-surface-variant w-full max-w-md max-h-[90vh] overflow-y-auto shadow-2xl">
            <div className="p-lg border-b border-surface-variant flex justify-between items-center">
              <h2 className="font-headline-md text-headline-md text-on-surface">
                {editingEvent ? t('events.editEvent') : t('events.createEvent')}
              </h2>
              <button
                onClick={() => setShowModal(false)}
                className="text-on-surface-variant hover:text-on-surface transition-colors"
              >
                <span className="material-symbols-outlined">close</span>
              </button>
            </div>

            <form onSubmit={(e) => e.preventDefault()} className="p-lg space-y-lg">
              <div className="space-y-xs">
                <label className="block font-label-sm text-on-surface">{t('form.title')}</label>
                <input
                  type="text"
                  value={form.title}
                  onChange={(e) => setForm({ ...form, title: e.target.value })}
                  required
                  placeholder={t('form.titlePlaceholder')}
                  className="w-full bg-surface border border-surface-variant rounded-lg px-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors"
                />
              </div>

              <div className="space-y-xs">
                <label className="block font-label-sm text-on-surface">{t('form.description')}</label>
                <textarea
                  value={form.description}
                  onChange={(e) => setForm({ ...form, description: e.target.value })}
                  required
                  placeholder={t('form.descriptionPlaceholder')}
                  className="w-full bg-surface border border-surface-variant rounded-lg px-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors min-h-[80px] resize-none"
                />
              </div>

              <div className="space-y-xs">
                <label className="block font-label-sm text-on-surface">{t('events.location')}</label>
                <AddressInput
                  value={form.location}
                  onChange={(address) => setForm({ ...form, location: address })}
                  required
                />
              </div>

              <div className="space-y-xs">
                <label className="block font-label-sm text-on-surface">{t('form.eventDate')}</label>
                <input
                  type="datetime-local"
                  value={form.eventDate}
                  onChange={(e) => setForm({ ...form, eventDate: e.target.value })}
                  required
                  className="w-full bg-surface border border-surface-variant rounded-lg px-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors"
                />
              </div>

              <div className="space-y-xs">
                <label className="block font-label-sm text-on-surface">{t('form.category')}</label>
                <select
                  value={form.category}
                  onChange={(e) => setForm({ ...form, category: e.target.value })}
                  className="w-full bg-surface border border-surface-variant rounded-lg px-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors"
                >
                  <option value="">-- {t('events.noCategory')} --</option>
                  <option value="Music">{t('events.categoryList.music')}</option>
                  <option value="Technology">{t('events.categoryList.technology')}</option>
                  <option value="Education">{t('events.categoryList.education')}</option>
                  <option value="Gaming">{t('events.categoryList.gaming')}</option>
                  <option value="Sports">{t('events.categoryList.sports')}</option>
                  <option value="Business">{t('events.categoryList.business')}</option>
                  <option value="Arts">{t('events.categoryList.arts')}</option>
                  <option value="Food">{t('events.categoryList.food')}</option>
                  <option value="Health">{t('events.categoryList.health')}</option>
                  <option value="Other">{t('events.categoryList.other')}</option>
                </select>
              </div>

              <div className="space-y-xs">
                <label className="block font-label-sm text-on-surface">{t('form.currency')}</label>
                <select
                  value={form.currency}
                  onChange={(e) => setForm({ ...form, currency: e.target.value })}
                  className="w-full bg-surface border border-surface-variant rounded-lg px-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors"
                >
                  <option value="USD">USD ($)</option>
                  <option value="VND">VND (₫)</option>
                  <option value="EUR">EUR (€)</option>
                  <option value="JPY">JPY (¥)</option>
                  <option value="GBP">GBP (£)</option>
                  <option value="AUD">AUD (A$)</option>
                  <option value="CAD">CAD (C$)</option>
                  <option value="SGD">SGD (S$)</option>
                  <option value="KRW">KRW (₩)</option>
                </select>
              </div>

              {isScheduling && (
                <div className="space-y-xs border border-amber-500/30 rounded-lg p-md bg-amber-500/5">
                  <label className="block font-label-sm text-amber-400">{t('form.publishAt')}</label>
                  <input
                    type="datetime-local"
                    value={form.publishAt}
                    onChange={(e) => setForm({ ...form, publishAt: e.target.value })}
                    required
                    className="w-full bg-surface border border-surface-variant rounded-lg px-sm py-sm font-body-sm text-on-surface focus:border-amber-500 focus:ring-1 focus:ring-amber-500 focus:outline-none transition-colors"
                  />
                  <p className="font-body-sm text-amber-400/70">{t('events.scheduleHint')}</p>
                </div>
              )}

              <div className="space-y-sm">
                <div className="flex items-center justify-between">
                  <label className="block font-label-sm text-on-surface">{t('events.ticketTiers')}</label>
                  <button
                    type="button"
                    onClick={addTier}
                    className="text-primary hover:text-primary-fixed font-label-sm text-label-sm flex items-center gap-xs"
                  >
                    <span className="material-symbols-outlined text-[16px]">add</span>
                    {t('events.addTier')}
                  </button>
                </div>
                {tiers.map((tier, index) => (
                  <div key={index} className="bg-surface rounded-lg border border-surface-variant p-sm space-y-xs">
                    <div className="flex items-center justify-between">
                      <span className="font-label-sm text-on-surface-variant">{t('events.tierIndex', { index: index + 1 })}</span>
                      <button
                        type="button"
                        onClick={() => removeTier(index)}
                        className="text-error hover:text-error/80"
                      >
                        <span className="material-symbols-outlined text-[16px]">close</span>
                      </button>
                    </div>
                    <input
                      type="text"
                      value={tier.tierName}
                      onChange={(e) => updateTier(index, 'tierName', e.target.value)}
                      placeholder={t('events.tierName')}
                      className="w-full bg-surface-container border border-surface-variant rounded px-sm py-xs font-body-sm text-on-surface focus:border-primary focus:outline-none"
                    />
                    <div className="flex gap-xs">
                      <div className="flex-1">
                        <input
                          type="number"
                          value={tier.price || ''}
                          onChange={(e) => updateTier(index, 'price', e.target.value)}
                          placeholder={t('events.price')}
                          min="0"
                          step="0.01"
                          className="w-full bg-surface-container border border-surface-variant rounded px-sm py-xs font-body-sm text-on-surface focus:border-primary focus:outline-none"
                        />
                      </div>
                      <div className="flex-1">
                        <input
                          type="number"
                          value={tier.totalQuantity || ''}
                          onChange={(e) => updateTier(index, 'totalQuantity', e.target.value)}
                          placeholder={t('events.quantity')}
                          min="1"
                          className="w-full bg-surface-container border border-surface-variant rounded px-sm py-xs font-body-sm text-on-surface focus:border-primary focus:outline-none"
                        />
                      </div>
                    </div>
                  </div>
                ))}
              </div>

              <div className="space-y-xs">
                <label className="block font-label-sm text-on-surface">Event Image</label>
                <input
                  type="file"
                  ref={fileInputRef}
                  accept="image/*"
                  onChange={handleImageUpload}
                  className="hidden"
                />
                <div className="flex items-center gap-md">
                  {imagePreview.localUrl ? (
                    <div className="relative">
                      <img
                        src={imagePreview.localUrl}
                        alt="Preview"
                        className="w-20 h-20 rounded-lg object-cover border border-surface-variant"
                      />
                      <button
                        type="button"
                        onClick={handleRemoveImage}
                        className="absolute -top-2 -right-2 w-6 h-6 bg-error text-on-error rounded-full flex items-center justify-center"
                      >
                        <span className="material-symbols-outlined text-[14px]">close</span>
                      </button>
                    </div>
                  ) : form.fileId ? (
                    <div className="relative">
                      <img
                        src={fileService.getFileUrl(form.fileId)}
                        alt="Event"
                        className="w-20 h-20 rounded-lg object-cover border border-surface-variant"
                      />
                      <button
                        type="button"
                        onClick={() => setForm(prev => ({ ...prev, fileId: null }))}
                        className="absolute -top-2 -right-2 w-6 h-6 bg-error text-on-error rounded-full flex items-center justify-center"
                      >
                        <span className="material-symbols-outlined text-[14px]">close</span>
                      </button>
                    </div>
                  ) : (
                    <button
                      type="button"
                      onClick={() => fileInputRef.current?.click()}
                      disabled={uploadingImage}
                      className="w-20 h-20 rounded-lg border-2 border-dashed border-outline-variant flex items-center justify-center text-on-surface-variant hover:border-primary hover:text-primary transition-colors disabled:opacity-50"
                    >
                      {uploadingImage ? (
                        <span className="material-symbols-outlined animate-spin">progress_activity</span>
                      ) : (
                        <span className="material-symbols-outlined">add_photo_alternate</span>
                      )}
                    </button>
                  )}
                  <span className="font-body-sm text-on-surface-variant">
                    {imagePreview.localUrl ? 'Image selected' : form.fileId ? 'Image uploaded' : 'Click to upload image'}
                  </span>
                </div>
              </div>

              <div className="flex gap-md pt-md">
                <button
                  type="button"
                  disabled={saving}
                  onClick={() => handleSubmit(true)}
                  className="flex-1 bg-emerald-600 hover:bg-emerald-500 text-white font-label-md py-sm rounded-lg transition-colors disabled:opacity-60 disabled:cursor-not-allowed"
                >
                  {saving ? t('common.loading') : t('events.publishNow')}
                </button>
                <button
                  type="button"
                  disabled={saving}
                  onClick={() => handleSubmit(false)}
                  className="flex-1 bg-amber-600 hover:bg-amber-500 text-white font-label-md py-sm rounded-lg transition-colors disabled:opacity-60 disabled:cursor-not-allowed"
                >
                  {saving ? t('common.loading') : t('events.schedulePublish')}
                </button>
                <button
                  type="button"
                  onClick={() => { setShowModal(false); setIsScheduling(false); }}
                  className="flex-1 bg-surface-container hover:bg-surface-container-high text-on-surface font-label-md py-sm rounded-lg transition-colors border border-surface-variant"
                >
                  {t('common.cancel')}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}