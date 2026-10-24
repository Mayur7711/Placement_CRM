import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { closeJob, deleteJob, getAdminJobs, publishJob } from "../services/adminJobService";
import { getErrorMessage } from "../utils/getErrorMessage";
import { formatDate } from "../utils/formatDate";
import StatusBadge from "../components/StatusBadge";

export default function AdminJobs() {
  const [jobs, setJobs] = useState(null);
  const [message, setMessage] = useState({ type: "", text: "" });
  const [reload, setReload] = useState(0);

  useEffect(() => {
    getAdminJobs()
      .then((res) => setJobs(res.data))
      .catch((err) => {
        setJobs([]);
        setMessage({ type: "error", text: getErrorMessage(err) });
      });
  }, [reload]);

  const runAction = async (action, successText) => {
    try {
      await action();
      setMessage({ type: "success", text: successText });
      setReload((r) => r + 1);
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    }
  };

  const handlePublish = (id) => runAction(() => publishJob(id), "Job published");

  const handleClose = (id) => {
    if (window.confirm("Close this job? Students will no longer be able to apply.")) {
      runAction(() => closeJob(id), "Job closed");
    }
  };

  const handleDelete = (id) => {
    if (window.confirm("Delete this job permanently?")) {
      runAction(() => deleteJob(id), "Job deleted");
    }
  };

  return (
    <div>
      <div className="row-between">
        <h2>Job Openings</h2>
        <Link to="/admin/jobs/new" className="link-button">+ Create job</Link>
      </div>

      {message.text && <div className={`alert ${message.type}`}>{message.text}</div>}

      <div className="card">
        {jobs === null && <p>Loading...</p>}
        {jobs && jobs.length === 0 && <p className="muted">No jobs created yet</p>}
        {jobs && jobs.length > 0 && (
          <table>
            <thead>
              <tr>
                <th>Title</th>
                <th>Company</th>
                <th>Location</th>
                <th>Package</th>
                <th>Last date</th>
                <th>Status</th>
                <th>Applicants</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {jobs.map((job) => (
                <tr key={job.id}>
                  <td>{job.title}</td>
                  <td>{job.company}</td>
                  <td>{job.location || "-"}</td>
                  <td>{job.salaryPackage ?? "-"} LPA</td>
                  <td>{formatDate(job.lastDate)}</td>
                  <td><StatusBadge status={job.status} /></td>
                  <td>
                    <Link to={`/admin/jobs/${job.id}/applicants`}>{job.applicantCount}</Link>
                  </td>
                  <td>
                    <div className="actions wrap">
                      {job.status !== "CLOSED" && (
                        <Link to={`/admin/jobs/${job.id}/edit`} className="link-button small-link">Edit</Link>
                      )}
                      {job.status === "DRAFT" && (
                        <button className="success" onClick={() => handlePublish(job.id)}>Publish</button>
                      )}
                      {job.status === "OPEN" && (
                        <button className="secondary" onClick={() => handleClose(job.id)}>Close</button>
                      )}
                      <button className="danger" onClick={() => handleDelete(job.id)}>Delete</button>
                    </div>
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