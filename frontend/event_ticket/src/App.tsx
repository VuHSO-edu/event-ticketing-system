import { BrowserRouter, Routes, Route, Navigate, Link, useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useAuthStore } from './stores/authStore';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import EventsPage from './pages/EventsPage';
import EventDetailPage from './pages/EventDetailPage';
import BookingDetailPage from './pages/BookingDetailPage';
import MyBookingsPage from './pages/MyBookingsPage';
import AdminEventsPage from './pages/AdminEventsPage';
import AdminUsersPage from './pages/AdminUsersPage';
import DashboardPage from './pages/DashboardPage';
import BookingAnalyticsPage from './pages/BookingAnalyticsPage';
import RevenuePage from './pages/RevenuePage';
import MonitoringPage from './pages/MonitoringPage';
import AdminLayout from './components/AdminLayout';
import OrganizerLayout from './components/OrganizerLayout';
import OrganizerDashboardPage from './pages/OrganizerDashboardPage';
import OrganizerAttendeesPage from './pages/OrganizerAttendeesPage';
import OrganizerStatisticsPage from './pages/OrganizerStatisticsPage';
import ProfilePage from './pages/ProfilePage';
import ChangePasswordPage from './pages/ChangePasswordPage';
import VerifyEmailPage from './pages/VerifyEmailPage';
import LanguageSwitcher from './components/LanguageSwitcher';
import { ToastProvider } from './contexts/ToastContext';

function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  return <>{children}</>;
}

function AdminRoute({ children }: { children: React.ReactNode }) {
  const user = useAuthStore((state) => state.user);
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (user?.role !== 'ADMIN') {
    return <Navigate to="/events" replace />;
  }

  return <>{children}</>;
}

function EventManagerRoute({ children }: { children: React.ReactNode }) {
  const user = useAuthStore((state) => state.user);
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (user?.role !== 'ADMIN' && user?.role !== 'ORGANIZER') {
    return <Navigate to="/events" replace />;
  }

  return <>{children}</>;
}

function OrganizerRoute({ children }: { children: React.ReactNode }) {
  const user = useAuthStore((state) => state.user);
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (user?.role !== 'ORGANIZER') {
    return <Navigate to="/events" replace />;
  }

  return <>{children}</>;
}

function AppShell() {
  const { t } = useTranslation();
  const user = useAuthStore((state) => state.user);
  const logout = useAuthStore((state) => state.logout);
  const location = useLocation();
  const isAuthPage = location.pathname === '/login' || location.pathname === '/register' || location.pathname === '/verify-email';

  return (
    <div className="app min-h-screen bg-background">
      {!isAuthPage && (
        <header className="fixed top-0 w-full z-50 bg-background/90 backdrop-blur-md border-b border-surface-container-highest px-gutter h-16 flex items-center shadow-lg shadow-primary-container/5">
          <nav className="max-w-[1440px] mx-auto w-full flex items-center justify-between">
            <Link to="/events" className="font-headline-md text-headline-md text-on-surface font-bold tracking-tighter">TicketFlow</Link>
            <div className="hidden md:flex items-center gap-lg">
              <Link to="/events" className="text-on-surface-variant hover:text-primary transition-colors font-body-md">{t('nav.discovery')}</Link>
              {user?.role !== 'ORGANIZER' && user?.role !== 'ADMIN' && (
                <Link to="/my-bookings" className="text-on-surface-variant hover:text-primary transition-colors font-body-md">{t('nav.myBookings')}</Link>
              )}
              {user?.role === 'ORGANIZER' && (
                <Link to="/organizer/dashboard" className="text-on-surface-variant hover:text-primary transition-colors font-body-md">{t('nav.dashboard')}</Link>
              )}
              {user?.role === 'ADMIN' && (
                <Link to="/admin/dashboard" className="text-on-surface-variant hover:text-primary transition-colors font-body-md">{t('nav.dashboard')}</Link>
              )}
            </div>
            <div className="flex items-center gap-md">
              <Link to="/profile" className="flex items-center gap-sm text-on-surface-variant hover:text-primary transition-colors">
                <span className="material-symbols-outlined text-[24px]">account_circle</span>
                <span className="font-body-sm text-body-sm hidden sm:inline">{user?.username}</span>
              </Link>
              <Link to="/change-password" className="text-on-surface-variant hover:text-primary transition-colors font-label-sm text-label-sm">
                <span className="material-symbols-outlined text-[20px] align-middle">lock</span>
              </Link>
              <button
                onClick={logout}
                className="text-primary hover:text-primary-fixed transition-colors font-label-md text-label-md px-md py-xs hover:bg-primary/10 rounded-DEFAULT"
              >
                {t('common.logout')}
              </button>
            </div>
          </nav>
        </header>
      )}

      <main className={isAuthPage ? '' : 'pt-[80px] pb-margin'}>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/verify-email" element={<VerifyEmailPage />} />
          <Route
            path="/events"
            element={
              <ProtectedRoute>
                <EventsPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/events/:id"
            element={
              <ProtectedRoute>
                <EventDetailPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/bookings/:id"
            element={
              <ProtectedRoute>
                <BookingDetailPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/my-bookings"
            element={
              user?.role === 'ORGANIZER' ? (
                <Navigate to="/organizer/dashboard" replace />
              ) : (
                <ProtectedRoute>
                  <MyBookingsPage />
                </ProtectedRoute>
              )
            }
          />
          <Route
            path="/admin/events"
            element={
              <EventManagerRoute>
                <AdminEventsPage />
              </EventManagerRoute>
            }
          />
          <Route path="/organizer" element={<OrganizerRoute><OrganizerLayout /></OrganizerRoute>}>
            <Route index element={<Navigate to="dashboard" replace />} />
            <Route path="dashboard" element={<OrganizerDashboardPage />} />
            <Route path="events" element={<AdminEventsPage />} />
            <Route path="attendees" element={<OrganizerAttendeesPage />} />
            <Route path="statistics" element={<OrganizerStatisticsPage />} />
          </Route>
          <Route path="/admin" element={<AdminRoute><AdminLayout /></AdminRoute>}>
            <Route index element={<Navigate to="dashboard" replace />} />
            <Route path="dashboard" element={<DashboardPage />} />
            <Route path="bookings" element={<BookingAnalyticsPage />} />
            <Route path="revenue" element={<RevenuePage />} />
            <Route path="users" element={<AdminUsersPage />} />
            <Route path="monitoring" element={<MonitoringPage />} />
          </Route>
          <Route
            path="/profile"
            element={
              <ProtectedRoute>
                <ProfilePage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/change-password"
            element={
              <ProtectedRoute>
                <ChangePasswordPage />
              </ProtectedRoute>
            }
          />
          <Route path="/" element={<Navigate to="/events" replace />} />
        </Routes>
      </main>

      {!isAuthPage && (
        <div className="fixed bottom-4 left-4 z-50">
          <LanguageSwitcher />
        </div>
      )}
    </div>
  );
}

function App() {
  return (
    <ToastProvider>
      <BrowserRouter>
        <AppShell />
      </BrowserRouter>
    </ToastProvider>
  );
}

export default App;
