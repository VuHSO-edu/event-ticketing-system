import { useEffect, useState, useRef } from 'react';
import { useTranslation } from 'react-i18next';
import { eventService, fileService } from '../services/api';
import { EventStatus } from '../types/api';
import type { EventResponse } from '../types/api';

interface CreateEventForm {
  title: string;
  description: string;
  location: string;
  eventDate: string;
  eventStatus: EventStatus;
  fileId: number | null;
}

export default function AdminEventsPage() {
  const { t } = useTranslation();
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
    fileId: null,
  });
  const [saving, setSaving] = useState(false);
  const [uploadingImage, setUploadingImage] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const loadEvents = async () => {
    setLoading(true);
    try {
      const response = await eventService.getEvents({ size: 100 });
      if (response.data.success) {
        setEvents(response.data.data.content);
      }
    } catch (err) {
      setError(t('messages.loadEventsFailed'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadEvents();
  }, []);

  const handleImageUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setUploadingImage(true);
    setError('');
    try {
      const response = await fileService.upload(file);
      if (response.data.success) {
        setForm(prev => ({ ...prev, fileId: response.data.data.id }));
      }
    } catch (err) {
      setError(t('messages.updateEventFailed'));
    } finally {
      setUploadingImage(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      const eventDateISO = new Date(form.eventDate).toISOString();
      if (editingEvent) {
        await eventService.updateEvent(editingEvent.id, { ...form, eventDate: eventDateISO, fileId: form.fileId || undefined });
      } else {
        await eventService.createEvent({ ...form, eventDate: eventDateISO, fileId: form.fileId || undefined });
      }
      setShowModal(false);
      setEditingEvent(null);
      setForm({ title: '', description: '', location: '', eventDate: '', eventStatus: EventStatus.DRAFT, fileId: null });
      loadEvents();
    } catch (err) {
      setError(editingEvent ? t('messages.updateEventFailed') : t('messages.createEventFailed'));
    } finally {
      setSaving(false);
    }
  };

  const handleEdit = (event: EventResponse) => {
    setEditingEvent(event);
    setForm({
      title: event.title,
      description: event.description,
      location: event.location,
      eventDate: event.eventDate.slice(0, 16),
      eventStatus: event.eventStatus,
      fileId: event.fileId || null,
    });
    setShowModal(true);
  };

  const handleDelete = async (id: number) => {
    if (!confirm(t('messages.confirmDelete'))) return;
    try {
      await eventService.deleteEvent(id);
      loadEvents();
    } catch (err) {
      setError(t('messages.deleteEventFailed'));
    }
  };

  const openCreateModal = () => {
    setEditingEvent(null);
    setForm({ title: '', description: '', location: '', eventDate: '', eventStatus: EventStatus.DRAFT, fileId: null });
    setShowModal(true);
  };

  if (loading) return <div className="loading">{t('common.loading')}</div>;

  return (
    <div className="min-h-screen flex flex-col">
      {/* Page Header */}
      <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4 pt-xl px-gutter lg:px-margin">
        <div>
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

            <form onSubmit={handleSubmit} className="p-lg space-y-lg">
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
                <input
                  type="text"
                  value={form.location}
                  onChange={(e) => setForm({ ...form, location: e.target.value })}
                  required
                  className="w-full bg-surface border border-surface-variant rounded-lg px-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors"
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
                <label className="block font-label-sm text-on-surface">{t('form.eventStatus')}</label>
                <select
                  value={form.eventStatus}
                  onChange={(e) => setForm({ ...form, eventStatus: e.target.value as EventStatus })}
                  className="w-full bg-surface border border-surface-variant rounded-lg px-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors"
                >
                  <option value={EventStatus.DRAFT}>{t('events.eventStatus.draft')}</option>
                  <option value={EventStatus.PUBLISHED}>{t('events.eventStatus.published')}</option>
                  <option value={EventStatus.CANCELLED}>{t('events.eventStatus.cancelled')}</option>
                  <option value={EventStatus.COMPLETED}>{t('events.eventStatus.completed')}</option>
                </select>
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
                  {form.fileId ? (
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
                  <span className="font-body-sm text-on-surface-variant">{form.fileId ? 'Image uploaded' : 'Click to upload image'}</span>
                </div>
              </div>

              <div className="flex gap-md pt-md">
                <button
                  type="submit"
                  disabled={saving}
                  className="flex-1 bg-primary-container hover:bg-primary-container/90 text-on-primary-container font-label-md py-sm rounded-lg transition-colors disabled:opacity-60 disabled:cursor-not-allowed"
                >
                  {saving ? t('common.loading') : t('common.save')}
                </button>
                <button
                  type="button"
                  onClick={() => setShowModal(false)}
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