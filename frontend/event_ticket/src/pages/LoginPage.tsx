import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { authService } from '../services/api';
import { useAuthStore } from '../stores/authStore';

export default function LoginPage() {
  const { t } = useTranslation();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();
  const login = useAuthStore((state) => state.login);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await authService.login(username, password);
      if (response.data.success && response.data.data) {
        const token = response.data.data.accessToken || response.data.data.refreshToken || 'token';
        login(response.data.data, token);
        navigate('/events');
      } else {
        setError(response.data.message || t('messages.loginFailed'));
      }
    } catch (err) {
      setError(t('messages.loginFailed'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-background flex items-center justify-center p-md">
      <div className="w-full max-w-md bg-surface-container-low rounded-xl shadow-2xl border border-surface-variant p-xl relative overflow-hidden">
        <div className="absolute -top-32 -left-32 w-64 h-64 bg-primary/10 rounded-full blur-3xl pointer-events-none"></div>
        <div className="absolute -bottom-32 -right-32 w-64 h-64 bg-primary/10 rounded-full blur-3xl pointer-events-none"></div>

        <div className="relative z-10">
          <div className="text-center mb-xl">
            <h1 className="text-white font-headline-lg font-black tracking-tighter text-display-xl mb-xs">TicketFlow</h1>
            <p className="font-body-sm text-on-surface-variant">{t('auth.loginTitle')}</p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-lg">
            {error && (
              <div className="bg-error/20 border border-error/30 text-error px-md py-sm rounded-lg font-body-sm">
                {error}
              </div>
            )}

            <div className="space-y-xs">
              <label htmlFor="username" className="block font-label-sm text-on-surface">{t('auth.username')}</label>
              <div className="relative">
                <span className="material-symbols-outlined absolute left-sm top-1/2 -translate-y-1/2 text-outline text-[20px]">person</span>
                <input
                  type="text"
                  id="username"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  required
                  placeholder={t('auth.username')}
                  className="w-full bg-surface border border-surface-variant rounded-lg pl-10 pr-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors placeholder:text-outline-variant"
                />
              </div>
            </div>

            <div className="space-y-xs">
              <div className="flex justify-between items-center">
                <label htmlFor="password" className="block font-label-sm text-on-surface">{t('auth.password')}</label>
                <a href="#" className="font-label-sm text-primary hover:text-primary-fixed transition-colors">{t('auth.forgotPassword')}</a>
              </div>
              <div className="relative">
                <span className="material-symbols-outlined absolute left-sm top-1/2 -translate-y-1/2 text-outline text-[20px]">lock</span>
                <input
                  type="password"
                  id="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                  placeholder="••••••••"
                  className="w-full bg-surface border border-surface-variant rounded-lg pl-10 pr-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors placeholder:text-outline-variant"
                />
              </div>
            </div>

            <div className="flex items-center">
              <input
                type="checkbox"
                id="remember"
                className="w-4 h-4 rounded border-surface-variant bg-surface text-primary focus:ring-primary focus:ring-offset-background"
              />
              <label htmlFor="remember" className="ml-2 block font-body-sm text-on-surface-variant">{t('auth.rememberMe')}</label>
            </div>

            <button
              type="submit"
              disabled={loading}
              className="w-full bg-primary-container text-on-primary-container font-label-md py-sm rounded-lg hover:bg-primary-container/90 active:scale-[0.98] transition-all flex justify-center items-center gap-2 disabled:opacity-60 disabled:cursor-not-allowed"
            >
              {t('auth.signIn')}
              <span className="material-symbols-outlined text-[20px]">arrow_forward</span>
            </button>
          </form>

          <div className="mt-lg">
            <div className="relative">
              <div className="absolute inset-0 flex items-center">
                <div className="w-full border-t border-surface-variant"></div>
              </div>
              <div className="relative flex justify-center text-sm">
                <span className="px-2 bg-surface-container-low font-body-sm text-outline">{t('auth.orContinueWith')}</span>
              </div>
            </div>
            <div className="mt-lg grid grid-cols-2 gap-sm">
              <button className="flex items-center justify-center gap-2 w-full bg-surface border border-surface-variant font-label-sm text-on-surface py-sm rounded-lg hover:bg-surface-variant transition-colors">
                <span className="material-symbols-outlined text-[18px]">mail</span>
                Email
              </button>
              <button className="flex items-center justify-center gap-2 w-full bg-surface border border-surface-variant font-label-sm text-on-surface py-sm rounded-lg hover:bg-surface-variant transition-colors">
                <span className="material-symbols-outlined text-[18px]">phone</span>
                Phone
              </button>
            </div>
          </div>

          <p className="mt-xl text-center font-body-sm text-on-surface-variant">
            {t('auth.dontHaveAccount')}{' '}
            <Link to="/register" className="font-label-sm text-primary hover:text-primary-fixed transition-colors">{t('auth.registerHere')}</Link>
          </p>
        </div>
      </div>
    </div>
  );
}