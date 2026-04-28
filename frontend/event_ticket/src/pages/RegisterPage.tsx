import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { authService } from '../services/api';
import { useAuthStore } from '../stores/authStore';

export default function RegisterPage() {
  const { t } = useTranslation();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [email, setEmail] = useState('');
  const [role, setRole] = useState('USER');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();
  const login = useAuthStore((state) => state.login);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await authService.register({ username, password, email, role });
      if (response.data.success) {
        login(response.data.data, 'jwt-token-placeholder');
        navigate('/events');
      } else {
        setError(response.data.message || t('messages.registerFailed'));
      }
    } catch (err) {
      setError(t('messages.registerFailed'));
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
            <p className="font-body-sm text-on-surface-variant">{t('auth.registerTitle')}</p>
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
              <label htmlFor="email" className="block font-label-sm text-on-surface">{t('auth.email')}</label>
              <div className="relative">
                <span className="material-symbols-outlined absolute left-sm top-1/2 -translate-y-1/2 text-outline text-[20px]">mail</span>
                <input
                  type="email"
                  id="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                  placeholder="your@email.com"
                  className="w-full bg-surface border border-surface-variant rounded-lg pl-10 pr-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors placeholder:text-outline-variant"
                />
              </div>
            </div>

            <div className="space-y-xs">
              <label htmlFor="password" className="block font-label-sm text-on-surface">{t('auth.password')}</label>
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

            <div className="space-y-xs">
              <label htmlFor="role" className="block font-label-sm text-on-surface">{t('users.role')}</label>
              <div className="relative">
                <select
                  id="role"
                  value={role}
                  onChange={(e) => setRole(e.target.value)}
                  className="w-full bg-surface border border-surface-variant rounded-lg px-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors appearance-none"
                >
                  <option value="USER">{t('users.roles.user')}</option>
                  <option value="ORGANIZER">{t('users.roles.organizer')}</option>
                </select>
                <span className="material-symbols-outlined absolute right-3 top-1/2 -translate-y-1/2 text-outline pointer-events-none text-[20px]">expand_more</span>
              </div>
            </div>

            <button
              type="submit"
              disabled={loading}
              className="w-full bg-primary-container text-on-primary-container font-label-md py-sm rounded-lg hover:bg-primary-container/90 active:scale-[0.98] transition-all flex justify-center items-center gap-2 disabled:opacity-60 disabled:cursor-not-allowed"
            >
              {t('auth.createAccount')}
              <span className="material-symbols-outlined text-[20px]">arrow_forward</span>
            </button>
          </form>

          <p className="mt-xl text-center font-body-sm text-on-surface-variant">
            {t('auth.alreadyHaveAccount')}{' '}
            <Link to="/login" className="font-label-sm text-primary hover:text-primary-fixed transition-colors">{t('auth.loginHere')}</Link>
          </p>
        </div>
      </div>
    </div>
  );
}