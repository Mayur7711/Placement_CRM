import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getMyApplications } from "../services/studentJobService";
import { getErrorMessage } from "../utils/getErrorMessage";
import { formatDate } from "../utils/formatDate";
import StatusBadge from "../components/StatusBadge";

export default function MyApplications() {
  const [applications, setApplications] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    getMyApplications()
      .then((res) => setApplications(res.data))
      .catch((err) => setError(getErrorMessage(err)));
  }, []);

  if (error) return <div className="alert error">{error}</div>;
  if (!applications) return <p>Loading...</p>;

  return (
    <div>
      <h2>My Applications</h2>
      <div className="card">
        {applications.length === 0 ? (
          <p className="muted">
            You have not applied to any job yet. <Link to="/student/jobs">Browse jobs</Link>
          </p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Job</th>
                <th>Company</th>
                <th>Location</th>
                <th>Applied on</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {applications.map((a) => (
                <tr key={a.id}>
                  <td>{a.jobTitle}</td>
                  <td>{a.company}</td>
                  <td>{a.location || "-"}</td>
                  <td>{formatDate(a.appliedAt)}</td>
                  <td>
                    <StatusBadge status={a.status} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}