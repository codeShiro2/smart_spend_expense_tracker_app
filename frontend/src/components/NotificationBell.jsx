import { useEffect, useRef, useState } from 'react'
import useAuth from '../context/useAuth'
import { listNotifications, listUnread, markRead, markAllRead } from '../api/notifications'

function BellIcon({ className }) {
  return (
    <svg className={className} viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
      <path d="M15 17H9" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
      <path d="M18 8a6 6 0 10-12 0v5l-2 2v1h16v-1l-2-2V8z" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  )
}

function timeAgo(iso) {
  try {
    const d = new Date(iso)
    const diff = Date.now() - d.getTime()
    const mins = Math.floor(diff / 60000)
    if (mins < 1) return 'just now'
    if (mins < 60) return `${mins}m`
    const hrs = Math.floor(mins / 60)
    if (hrs < 24) return `${hrs}h`
    const days = Math.floor(hrs / 24)
    return `${days}d`
  } catch {
    return iso
  }
}

export default function NotificationBell() {
  const { user } = useAuth()
  const [open, setOpen] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [notifications, setNotifications] = useState([])
  const [unread, setUnread] = useState(0)
  const panelRef = useRef()

  useEffect(() => {
    if (!user || !user.id) return
    fetchUnread()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user])

  useEffect(() => {
    function onDoc(event) {
      if (!panelRef.current) return
      if (!panelRef.current.contains(event.target)) setOpen(false)
    }
    document.addEventListener('click', onDoc)
    return () => document.removeEventListener('click', onDoc)
  }, [])

  async function fetchUnread() {
    setError('')
    try {
      const list = await listUnread(user.id)
      setUnread(Array.isArray(list) ? list.length : 0)
    } catch (err) {
      setError(err.message || 'Failed to load notifications')
    }
  }

  async function openPanel() {
    setOpen((s) => !s)
    if (open) return
    if (!user || !user.id) return
    setLoading(true)
    setError('')
    try {
      const list = await listNotifications(user.id)
      setNotifications(list || [])
      const unreadList = await listUnread(user.id)
      setUnread(Array.isArray(unreadList) ? unreadList.length : 0)
    } catch (err) {
      setError(err.message || 'Failed to load notifications')
    } finally {
      setLoading(false)
    }
  }

  async function handleMarkRead(id) {
    try {
      await markRead(id, user.id)
      setNotifications((prev) => prev.map((n) => (n.id === id ? { ...n, _read: true } : n)))
      fetchUnread()
    } catch (err) {
      setError(err.message || 'Failed to mark read')
    }
  }

  async function handleMarkAll() {
    try {
      await markAllRead(user.id)
      setNotifications((prev) => prev.map((n) => ({ ...n, _read: true })))
      setUnread(0)
    } catch (err) {
      setError(err.message || 'Failed to mark all')
    }
  }

  return (
    <div className="relative" ref={panelRef}>
      <button onClick={openPanel} className="relative p-2 rounded hover:bg-gray-100">
        <BellIcon className="w-6 h-6 text-gray-700" />
        {unread > 0 && (
          <span className="absolute -top-0 -right-0 inline-flex items-center justify-center px-2 py-0.5 text-xs font-bold leading-none text-white bg-red-600 rounded-full">{unread}</span>
        )}
      </button>

      {open && (
        <div className="absolute right-0 mt-2 w-80 max-h-96 overflow-auto bg-white shadow-lg rounded border z-50">
          <div className="p-3 border-b flex items-center justify-between">
            <div className="font-medium">Notifications</div>
            <div className="text-sm text-gray-500">{unread} unread</div>
          </div>

          <div className="p-2">
            <div className="flex justify-end mb-2">
              <button onClick={handleMarkAll} className="text-sm text-blue-600 hover:underline">Mark all read</button>
            </div>

            {loading && <div className="p-4 text-gray-500">Loading...</div>}
            {error && <div className="p-2 text-red-600">{error}</div>}

            {!loading && notifications.length === 0 && <div className="p-4 text-gray-500">No notifications.</div>}

            {!loading && notifications.map((n) => (
              <div key={n.id} className={`p-3 border-b flex items-start gap-3 ${n._read ? 'bg-white' : 'bg-blue-50'}`}>
                <div className="flex-1">
                  <div className="flex items-center justify-between">
                    <div className="font-medium text-sm">{n.title}</div>
                    <div className="text-xs text-gray-500">{timeAgo(n.createdAt)}</div>
                  </div>
                  <div className="text-sm text-gray-700 mt-1">{n.message}</div>
                </div>
                {!n._read && (
                  <div>
                    <button onClick={() => handleMarkRead(n.id)} className="text-sm text-blue-600 hover:underline">Mark</button>
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
