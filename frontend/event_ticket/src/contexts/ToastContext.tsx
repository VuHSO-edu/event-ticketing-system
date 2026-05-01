import { createContext, useContext, useState, useCallback, useEffect, type ReactNode } from 'react';

interface Toast {
  id: number;
  message: string;
  type: 'error' | 'success' | 'info';
}

interface ToastContextValue {
  toasts: Toast[];
  addToast: (message: string, type: Toast['type']) => void;
}

const ToastContext = createContext<ToastContextValue>({
  toasts: [],
  addToast: () => {},
});

let toastId = 0;

let globalAddToast: ((message: string, type: Toast['type']) => void) | null = null;

export function showToast(message: string, type: Toast['type'] = 'error') {
  if (globalAddToast) {
    globalAddToast(message, type);
  }
}

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([]);

  const addToast = useCallback((message: string, type: Toast['type']) => {
    const id = ++toastId;
    setToasts((prev) => [...prev, { id, message, type }]);
    setTimeout(() => {
      setToasts((prev) => prev.filter((t) => t.id !== id));
    }, 4000);
  }, []);

  useEffect(() => {
    globalAddToast = addToast;
    return () => {
      globalAddToast = null;
    };
  }, [addToast]);

  return (
    <ToastContext.Provider value={{ toasts, addToast }}>
      {children}
      <div className="fixed top-20 right-4 z-[100] flex flex-col gap-sm pointer-events-none">
        {toasts.map((toast) => (
          <div
            key={toast.id}
            className={`pointer-events-auto px-md py-sm rounded-lg font-body-sm text-body-sm shadow-lg animate-slide-in max-w-sm ${
              toast.type === 'error'
                ? 'bg-error/20 border border-error/30 text-error'
                : toast.type === 'success'
                ? 'bg-emerald-500/20 border border-emerald-500/30 text-emerald-400'
                : 'bg-primary/20 border border-primary/30 text-primary'
            }`}
          >
            <div className="flex items-start gap-sm">
              <span className="material-symbols-outlined text-[18px] mt-0.5">
                {toast.type === 'error' ? 'error' : toast.type === 'success' ? 'check_circle' : 'info'}
              </span>
              <span>{toast.message}</span>
            </div>
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}

export function useToast() {
  return useContext(ToastContext);
}
