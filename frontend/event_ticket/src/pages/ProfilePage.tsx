import { useEffect, useState, useRef } from 'react';
import { useTranslation } from 'react-i18next';
import { userService, fileService } from '../services/api';
import type { UserProfileResponse } from '../types/api';

export default function ProfilePage() {
  const { t } = useTranslation();
  const [user, setUser] = useState<UserProfileResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [updating, setUpdating] = useState(false);
  const [success, setSuccess] = useState('');
  const [form, setForm] = useState({ email: '', fileId: null as number | null });
  const [uploadingImage, setUploadingImage] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const loadProfile = async () => {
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
  };

  useEffect(() => {
    loadProfile();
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
        setSuccess(t('messages.updateEventSuccess'));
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
    setSuccess('');
    try {
      const response = await userService.updateProfile({ email: form.email, fileId: form.fileId || undefined });
      if (response.data.success) {
        setUser(response.data.data);
        setSuccess(t('messages.updateEventSuccess'));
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
      <div className="bg-surface-container-low rounded-xl p-lg border border-surface-container-highest shadow-lg shadow-primary-container/5 mb-lg">
        <h1 className="font-display-xl text-display-xl text-on-surface mb-lg flex items-center gap-md">
          <span className="material-symbols-outlined text-primary" style={{ fontVariationSettings: "'FILL' 1" }}>account_circle</span>
          {t('users.title')}
        </h1>

        {error && (
          <div className="bg-error/20 border border-error/30 text-error px-md py-sm rounded-lg font-body-sm mb-md">
            {error}
          </div>
        )}

        {success && (
          <div className="bg-emerald-500/20 border border-emerald-500/30 text-emerald-400 px-md py-sm rounded-lg font-body-sm mb-md">
            {success}
          </div>
        )}

        <div className="space-y-md">
          <div className="flex items-center gap-md p-md bg-surface rounded-lg border border-surface-variant">
            <span className="material-symbols-outlined text-on-surface-variant">badge</span>
            <div>
              <p className="font-label-sm text-label-sm text-on-surface-variant uppercase tracking-wider">{t('users.username')}</p>
              <p className="font-body-md text-body-md text-on-surface">{user?.username}</p>
            </div>
          </div>

          <div className="flex items-center gap-md p-md bg-surface rounded-lg border border-surface-variant">
            <span className="material-symbols-outlined text-on-surface-variant">mail</span>
            <div>
              <p className="font-label-sm text-label-sm text-on-surface-variant uppercase tracking-wider">{t('users.email')}</p>
              <p className="font-body-md text-body-md text-on-surface">{user?.email}</p>
            </div>
          </div>

          <div className="flex items-center gap-md p-md bg-surface rounded-lg border border-surface-variant">
            <span className="material-symbols-outlined text-on-surface-variant">shield</span>
            <div>
              <p className="font-label-sm text-label-sm text-on-surface-variant uppercase tracking-wider">{t('users.role')}</p>
              <span className={`inline-flex items-center px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider border ${
                user?.role === 'ADMIN'
                  ? 'bg-primary/10 text-primary border-primary/20'
                  : user?.role === 'ORGANIZER'
                  ? 'bg-secondary/10 text-secondary border-secondary/20'
                  : 'bg-on-surface-variant/10 text-on-surface-variant border-on-surface-variant/20'
              }`}>
                {t(`users.roles.${user?.role.toLowerCase()}`)}
              </span>
            </div>
          </div>

          <div className="flex items-center gap-md p-md bg-surface rounded-lg border border-surface-variant">
            <div className="w-16 h-16 rounded-full overflow-hidden bg-primary-container flex items-center justify-center flex-shrink-0">
              {form.fileId ? (
                <img
                  src={fileService.getFileUrl(form.fileId)}
                  alt="Avatar"
                  className="w-full h-full object-cover"
                />
              ) : (
                <span className="material-symbols-outlined text-on-primary-container text-2xl">person</span>
              )}
            </div>
            <div className="flex-1">
              <p className="font-label-sm text-label-sm text-on-surface-variant uppercase tracking-wider mb-xs">{t('nav.profile')}</p>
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
                className="text-primary hover:text-primary-fixed transition-colors font-label-md text-label-md flex items-center gap-xs disabled:opacity-50"
              >
                <span className="material-symbols-outlined text-[18px]">{uploadingImage ? 'progress_activity' : 'upload'}</span>
                {uploadingImage ? t('common.loading') : t('common.edit')}
              </button>
            </div>
          </div>
        </div>
      </div>

      <div className="bg-surface-container-low rounded-xl p-lg border border-surface-container-highest shadow-lg shadow-primary-container/5">
        <h2 className="font-headline-md text-headline-md text-on-surface mb-md flex items-center gap-xs">
          <span className="material-symbols-outlined">edit</span>
          {t('common.edit')} Profile
        </h2>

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
          </div>
        </form>
      </div>
    </div>
  );
}