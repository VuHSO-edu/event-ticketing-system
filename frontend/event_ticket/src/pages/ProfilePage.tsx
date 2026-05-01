import { useEffect, useState, useRef, useCallback } from 'react';
import { useTranslation } from 'react-i18next';
import { userService, fileService } from '../services/api';
import { showToast } from '../contexts/ToastContext';
import type { UserProfileResponse } from '../types/api';

export default function ProfilePage() {
  const { t } = useTranslation();
  const [user, setUser] = useState<UserProfileResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [updating, setUpdating] = useState(false);
  const [editMode, setEditMode] = useState(false);
  const [form, setForm] = useState({ email: '', fileId: null as number | null });
  const [uploadingImage, setUploadingImage] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);
  const isLoaded = useRef(false);

  const loadProfile = useCallback(async () => {
    setLoading(true);
    try {
      const response = await userService.getProfile();
      if (response.data.success) {
        setUser(response.data.data);
        setForm({ email: response.data.data.email, fileId: response.data.data.fileId || null });
      }
    } catch (err) {
      setError(t('messages.loadUsersFailed'));
    } finally {
      setLoading(false);
    }
  }, [t]);

  useEffect(() => {
    if (isLoaded.current) return;
    isLoaded.current = true;
    loadProfile();
  }, [loadProfile]);

  const handleImageUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setUploadingImage(true);
    setError('');
    try {
      if (form.fileId) {
        await fileService.deleteFile(form.fileId, 'event');
      }
      const response = await fileService.upload(file, 'event');
      if (response.data.id) {
        const newFileId = response.data.id;
        setForm(prev => ({ ...prev, fileId: newFileId }));
        const updateResponse = await userService.updateProfile({ email: form.email, fileId: newFileId });
        if (updateResponse.data.success) {
          setUser(prev => prev ? { ...prev, fileId: newFileId } : null);
          showToast(t('messages.updateEventSuccess'), 'success');
        }
      }
    } catch (err) {
      setError(t('messages.updateEventFailed'));
    } finally {
      setUploadingImage(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setUpdating(true);
    setError('');
    try {
      const response = await userService.updateProfile({ email: form.email, fileId: form.fileId || undefined });
      if (response.data.success) {
        setUser(response.data.data);
        setEditMode(false);
        showToast(t('messages.updateEventSuccess'), 'success');
      }
    } catch (err) {
      setError(t('messages.updateEventFailed'));
    } finally {
      setUpdating(false);
    }
  };

  if (loading) return <div className="loading">{t('common.loading')}</div>;

  return (
    <div className="max-w-2xl mx-auto pt-xl pb-margin px-gutter">
      <div className="bg-surface-container-low rounded-xl border border-surface-container-highest shadow-lg shadow-primary-container/5 overflow-hidden">
        <div className="bg-gradient-to-br from-primary to-primary-container h-32"></div>

        <div className="px-lg pb-lg">
          <div className="relative -mt-16 mb-md">
            <div className="w-32 h-32 rounded-full overflow-hidden bg-surface border-4 border-surface-container-low shadow-lg mx-auto flex items-center justify-center">
              {user?.fileId ? (
                <img
                  src={fileService.getFileUrl(user.fileId, 'event')}
                  alt="Avatar"
                  className="w-full h-full object-cover"
                />
              ) : (
                <span className="material-symbols-outlined text-on-primary-container text-5xl" style={{ fontVariationSettings: "'FILL' 1" }}>person</span>
              )}
            </div>

            {editMode && (
              <>
                <input
                  type="file"
                  ref={fileInputRef}
                  accept="image/*"
                  onChange={handleImageUpload}
                  className="hidden"
                />
                <button
                  type="button"
                  onClick={() => fileInputRef.current?.click()}
                  disabled={uploadingImage}
                  className="absolute bottom-0 right-1/2 translate-x-1/2 translate-y-1/2 bg-surface-container-high hover:bg-surface-container-highest text-on-surface-variant font-label-sm text-label-sm px-md py-xs rounded-full shadow-md flex items-center gap-xs transition-colors disabled:opacity-50"
                >
                  <span className="material-symbols-outlined text-[16px]">{uploadingImage ? 'progress_activity' : 'camera_alt'}</span>
                  {uploadingImage ? t('common.loading') : t('common.edit')}
                </button>
              </>
            )}
          </div>

          <div className="text-center mb-lg">
            <h1 className="font-headline-lg text-headline-lg text-on-surface mb-xs">{user?.username}</h1>
            <span className={`inline-flex items-center px-3 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider border ${
              user?.role === 'ADMIN'
                ? 'bg-primary/10 text-primary border-primary/20'
                : user?.role === 'ORGANIZER'
                ? 'bg-secondary/10 text-secondary border-secondary/20'
                : 'bg-on-surface-variant/10 text-on-surface-variant border-on-surface-variant/20'
            }`}>
              {t(`users.roles.${user?.role.toLowerCase()}`)}
            </span>
          </div>

          {error && (
            <div className="bg-error/20 border border-error/30 text-error px-md py-sm rounded-lg font-body-sm mb-md">
              {error}
            </div>
          )}

          {editMode ? (
            <form onSubmit={handleSubmit} className="space-y-md">
              <div className="space-y-xs">
                <label className="block font-label-sm text-on-surface">{t('users.email')}</label>
                <input
                  type="email"
                  value={form.email}
                  onChange={(e) => setForm({ ...form, email: e.target.value })}
                  required
                  className="w-full bg-surface border border-surface-variant rounded-lg px-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors"
                />
              </div>
              <div className="flex gap-md pt-md">
                <button
                  type="submit"
                  disabled={updating}
                  className="flex-1 bg-primary-container hover:bg-primary-container/90 text-on-primary-container font-label-md py-sm rounded-lg transition-colors disabled:opacity-60 disabled:cursor-not-allowed flex items-center justify-center gap-xs"
                >
                  {updating ? (
                    <>
                      <span className="material-symbols-outlined animate-spin">progress_activity</span>
                      {t('common.loading')}
                    </>
                  ) : (
                    <>
                      <span className="material-symbols-outlined">save</span>
                      {t('common.save')}
                    </>
                  )}
                </button>
                <button
                  type="button"
                  onClick={() => setEditMode(false)}
                  className="flex-1 bg-surface-container hover:bg-surface-container-high text-on-surface font-label-md py-sm rounded-lg transition-colors border border-surface-variant"
                >
                  {t('common.cancel')}
                </button>
              </div>
            </form>
          ) : (
            <>
              <div className="space-y-md mb-lg">
                <div className="flex items-center gap-md p-md bg-surface rounded-lg border border-surface-variant">
                  <span className="material-symbols-outlined text-on-surface-variant">mail</span>
                  <div>
                    <p className="font-label-sm text-label-sm text-on-surface-variant uppercase tracking-wider">{t('users.email')}</p>
                    <p className="font-body-md text-body-md text-on-surface">{user?.email}</p>
                  </div>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setEditMode(true)}
                className="w-full bg-primary-container hover:bg-primary-container/90 text-on-primary-container font-label-md py-sm rounded-lg transition-colors flex items-center justify-center gap-xs"
              >
                <span className="material-symbols-outlined">edit</span>
                {t('common.edit')}
              </button>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
