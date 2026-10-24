import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getStudentDashboard } from "../services/studentService";
import { getErrorMessage } from "../utils/getErrorMessage";
import ProgressBar from "../components/ProgressBar";
import StatusBadge from "../components/StatusBadge";

export default function StudentDashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    getStudentDashboard()
      .then((res) => setData(res.data))
      .catch((err) => setError(getErrorMessage(err)));
  }, []);

  if (error) return <div className="alert error">{error}</div>;
  if (!data) return <p>Loading...</p>;

  return (
    <div>
      <h2>Welcome, {data.fullName}</h2>

      <div className="grid">
        <div className="card">
          <h4>Profile completion</h4>
          <ProgressBar value={data.completionPercentage} />
          <p>{data.completionPercentage}% complete</p>
          <Link to="/student/profile">Edit profile</Link>
        </div>

        <div className="card">
          <h4>Placement status</h4>
          <StatusBadge status={data.placementStatus} />
          {data.placementRemark && <p className="muted">Remark: {data.placementRemark}</p>}
        </div>

        <div className="card">
          <h4>Open jobs</h4>
          <p className="big">{data.openJobs}</p>
        </div>

        <div className="card">
          <h4>My applications</h4>
          <p className="big">{data.totalApplications}</p>
          <p className="muted">
            Shortlisted {data.shortlisted} | Selected {data.selected} | Rejected {data.rejected}
          </p>
        </div>

        <div className="card">
          <h4>Unread notifications</h4>
          <p className="big">{data.unreadNotifications}</p>
        </div>
      </div>

      <div className="card section">
        <h4>Recent notifications</h4>
        {data.recentNotifications.length === 0 ? (
          <p className="muted">No notifications yet</p>
        ) : (
          <ul>
            {data.recentNotifications.map((n) => (
              <li key={n.id}>{n.message}</li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}