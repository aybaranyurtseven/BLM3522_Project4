import { useState, useCallback } from 'react';

export default function useToast() {
  const [toasts, setToasts] = useState([]);

  const addToast = useCallback((message, type = 'info', duration = 4000) => {
    const id = Date.now();
    setToasts((prev) => [...prev, { id, message, type }]);
    setTimeout(() => {
      setToasts((prev) => prev.filter((t) => t.id !== id));
    }, duration);
  }, []);

  const ToastContainer = () => (
    <>
      {toasts.map((toast, i) => (
        <div
          key={toast.id}
          className={`toast ${toast.type}`}
          style={{ top: `${20 + i * 60}px` }}
        >
          {toast.message}
        </div>
      ))}
    </>
  );

  return { addToast, ToastContainer };
}
