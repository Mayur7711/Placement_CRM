import { useEffect, useState } from "react";
import { getNotifications, markNotificationRead } from "../services/notificationService";
import { getErrorMessage } from "../utils/getErrorMessage";
import { formatDateTime } from "../utils/formatDate";

export default function Notifications() {
  const [notifications, setNotifications] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    getNotifications()
      .then((res) => setNotifications(res.data))
      .catch((err) => setError(getErrorMessage(err)));
  }, []);

  const handleRead = async (id) => {
    try {
      await markNotificationRead(id);
      setNotifications(notifications.map((n) => (n.id === id ? { ...n, seen: true } : n)));
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  if (error) return <div className="alert error">{error}</div>;
  if (!notifications) return <p>Loading...</p>;

  return (
    <div>
      <h2>Notifications</h2>
      <div className="card">
        {notifications.length === 0 && <p className="muted">No notifications yet</p>}
        {notifications.map((n) => (
          <div key={n.id} className={`note ${n.seen ? "" : "note-unread"}`}>
            <div>
              <div>{n.message}</div>
              <small className="muted">{formatDateTime(n.createdAt)}</small>
            </div>
            {!n.seen && (
              <button className="small" onClick={() => handleRead(n.id)}>
                Mark as read
              </button>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}