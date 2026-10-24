import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getAdminDashboard } from "../services/adminService";
import { getErrorMessage } from "../utils/getErrorMessage";

export default function AdminDashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    getAdminDashboard()
      .then((res) => setData(res.data))
      .catch((err) => setError(getErrorMessage(err)));
  }, []);

  if (error) return <div className="alert error">{error}</div>;
  if (!data) return <p>Loading...</p>;

  return (
    <div>
      <h2>Admin Dashboard</h2>

      <div className="grid">
        <div className="card">
          <h4>Pending registrations</h4>
          <p className="big">{data.pendingRegistrations}</p>
          <Link to="/admin/registrations">Review</Link>
        </div>
        <div className="card">
          <h4>Pending placement requests</h4>
          <p className="big">{data.pendingPlacements}</p>
          <Link to="/admin/placements">Review</Link>
        </div>
        <div className="card">
          <h4>Open jobs</h4>
          <p className="big">{data.openJobs}</p>
          <p className="muted">Total jobs: {data.totalJobs}</p>
        </div>
        <div className="card">
          <h4>Applications</h4>
          <p className="big">{data.totalApplications}</p>
          <p className="muted">
            Shortlisted {data.shortlisted} | Selected {data.selected}
          </p>
        </div>
      </div>
    </div>
  );
}