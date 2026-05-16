import { useEffect, useState, useCallback, useRef } from 'react';
import { useTranslation } from 'react-i18next';
import { userService } from '../services/api';
import type { UserProfileResponse } from '../types/api';

export default function AdminUsersPage() {
  const { t } = useTranslation();
  const [users, setUsers] = useState<UserProfileResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [deletingId, setDeletingId] = useState<number | null>(null);

  const isLoaded = useRef(false);

  const loadUsers = useCallback(async () => {
    console.log('[AdminUsersPage] Calling getAllUsers API...');
    setLoading(true);
    try {
      const response = await userService.getAllUsers();
      console.log('[AdminUsersPage] getAllUsers response:', response);
      if (response.data.success) {
        setUsers(response.data.data);
      }
    } catch (err) {
      console.error('[AdminUsersPage] Load users error:', err);
      setError(t('messages.loadUsersFailed'));
    } finally {
      setLoading(false);
    }
  }, [t]);

  const handleDelete = async (id: number) => {
    if (!confirm(t('messages.confirmDelete'))) return;
    setDeletingId(id);
    try {
      await userService.deleteUser(id);
      loadUsers();
    } catch (err) {
      setError(t('messages.deleteUserFailed'));
    } finally {
      setDeletingId(null);
    }
  };

  useEffect(() => {
    if (isLoaded.current) return;
    isLoaded.current = true;
    console.log('[AdminUsersPage] Mounting, loading users...');
    loadUsers();
  }, [loadUsers]);

  if (loading) return <div className="loading">{t('common.loading')}</div>;

  return (
    <div className="flex-1 overflow-y-auto p-6 lg:p-10 min-h-screen">
      {/* Page Header */}
      <div className="flex flex-col md:flex-row justify-between items-start md:items-end mb-8 gap-4">
        <div>
          <h1 className="font-headline-lg text-headline-lg text-white mb-2">{t('users.title')}</h1>
          <p className="font-body-md text-body-md text-on-surface-variant">{t('users.manageUsers')}</p>
        </div>
      </div>

      {error && (
        <div className="bg-error/20 border border-error/30 text-error px-md py-sm rounded-lg font-body-sm mb-md">
          {error}
        </div>
      )}

      {/* Users Table */}
      <div className="bg-[#1A1C2E] border border-slate-800 rounded-lg overflow-hidden shadow-[0_10px_20px_rgba(18,74,240,0.05)]">
        <div className="p-6 border-b border-slate-800 bg-[#151724]">
          <h3 className="font-headline-md text-headline-md text-white">{t('users.title')}</h3>
        </div>

        {users.length === 0 ? (
          <div className="p-8 text-center text-on-surface-variant">
            <span className="material-symbols-outlined text-[64px] text-outline/20 mb-md block">group</span>
            <p className="font-body-lg text-body-lg">{t('users.noUsers')}</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-slate-800 font-label-md text-label-md text-on-surface-variant bg-[#1A1C2E]">
                  <th className="py-4 px-6 font-medium">{t('users.userId')}</th>
                  <th className="py-4 px-6 font-medium">{t('users.username')}</th>
                  <th className="py-4 px-6 font-medium hidden sm:table-cell">{t('users.email')}</th>
                  <th className="py-4 px-6 font-medium">{t('users.role')}</th>
                  <th className="py-4 px-6 font-medium text-right">{t('common.actions')}</th>
                </tr>
              </thead>
              <tbody className="font-body-sm text-body-sm divide-y divide-slate-800/50">
                {users.map((user) => (
                  <tr key={user.id} className="group hover:bg-[#151724] transition-colors relative">
                    <td className="py-4 px-6 relative">
                      <div className="absolute left-0 top-0 bottom-0 w-1 bg-primary scale-y-0 group-hover:scale-y-100 transition-transform origin-center"></div>
                      <span className="font-medium text-on-surface-variant">{user.id}</span>
                    </td>
                    <td className="py-4 px-6 font-medium text-white">{user.username}</td>
                    <td className="py-4 px-6 text-on-surface-variant hidden sm:table-cell">{user.email}</td>
                    <td className="py-4 px-6">
                      <span className={`inline-flex items-center px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider border ${
                        user.role === 'ADMIN'
                          ? 'bg-primary/10 text-primary border-primary/20'
                          : user.role === 'ORGANIZER'
                          ? 'bg-secondary/10 text-secondary border-secondary/20'
                          : 'bg-on-surface-variant/10 text-on-surface-variant border-on-surface-variant/20'
                      }`}>
                        {t(`users.roles.${user.role.toLowerCase()}`)}
                      </span>
                    </td>
                    <td className="py-4 px-6 text-right">
                      <button
                        onClick={() => handleDelete(user.id)}
                        disabled={deletingId === user.id}
                        className="text-error hover:text-white font-label-md text-label-md transition-colors px-3 py-1.5 border border-error/30 rounded-DEFAULT hover:bg-error/10 disabled:opacity-50 disabled:cursor-not-allowed"
                      >
                        {deletingId === user.id ? t('common.loading') : t('common.delete')}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {/* Footer */}
        {users.length > 0 && (
          <div className="p-4 border-t border-slate-800 bg-[#151724] flex justify-between items-center">
            <span className="font-body-sm text-body-sm text-on-surface-variant">Showing {users.length} {t('users.title').toLowerCase()}</span>
          </div>
        )}
      </div>
    </div>
  );
}