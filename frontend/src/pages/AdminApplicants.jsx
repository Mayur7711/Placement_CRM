import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import {
  getAdminJob,
  getApplicants,
  getResumeBlob,
  updateApplicationStatus,
} from "../services/adminJobService";
import { getErrorMessage } from "../utils/getErrorMessage";
import { formatDate } from "../utils/formatDate";
import StatusBadge from "../components/StatusBadge";

const NEXT_STATUSES = ["SHORTLISTED", "SELECTED", "REJECTED"];

export default function AdminApplicants() {
  const { id } = useParams();
  const [job, setJob] = useState(null);
  const [applicants, setApplicants] = useState(null);
  const [message, setMessage] = useState({ type: "", text: "" });
  const [reload, setReload] = useState(0);

  useEffect(() => {
    getAdminJob(id)
      .then((res) => setJob(res.data))
      .catch((err) => setMessage({ type: "error", text: getErrorMessage(err) }));
  }, [id]);

  useEffect(() => {
    getApplicants(id)
      .then((res) => setApplicants(res.data))
      .catch((err) => {
        setApplicants([]);
        setMessage({ type: "error", text: getErrorMessage(err) });
      });
  }, [id, reload]);

  const handleStatus = async (applicationId, status) => {
    if (!status) return;
    try {
      await updateApplicationStatus(applicationId, status);
      setMessage({ type: "success", text: `Application marked as ${status}` });
      setReload((r) => r + 1);
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    }
  };

  const handleResume = async (applicationId) => {
    try {
      const res = await getResumeBlob(applicationId);
      const url = URL.createObjectURL(new Blob([res.data], { type: "application/pdf" }));
      window.open(url, "_blank");
    } catch {
      setMessage({ type: "error", text: "Resume is not available" });
    }
  };

  return (
    <div>
      <Link to="/admin/jobs">Back to jobs</Link>
      <h2>Applicants {job ? `for ${job.title} at ${job.company}` : ""}</h2>

      {message.text && <div className={`alert ${message.type}`}>{message.text}</div>}

      <div className="card">
        {applicants === null && <p>Loading...</p>}
        {applicants && applicants.length === 0 && <p className="muted">No applications yet</p>}
        {applicants && applicants.length > 0 && (
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>College</th>
                <th>CGPA</th>
                <th>Skills</th>
                <th>Applied on</th>
                <th>Cover note</th>
                <th>Resume</th>
                <th>Status</th>
                <th>Change</th>
              </tr>
            </thead>
            <tbody>
              {applicants.map((a) => (
                <tr key={a.applicationId}>
                  <td>{a.fullName}</td>
                  <td>{a.email}</td>
                  <td>{a.phone || "-"}</td>
                  <td>{a.college || "-"}</td>
                  <td>{a.cgpa ?? "-"}</td>
                  <td>{a.skills || "-"}</td>
                  <td>{formatDate(a.appliedAt)}</td>
                  <td>{a.coverNote || "-"}</td>
                  <td>
                    {a.resumeUploaded ? (
                      <button className="small" onClick={() => handleResume(a.applicationId)}>View</button>
                    ) : (
                      "-"
                    )}
                  </td>
                  <td><StatusBadge status={a.status} /></td>
                  <td>
                    <select
                      className="inline"
                      value=""
                      onChange={(e) => handleStatus(a.applicationId, e.target.value)}
                    >
                      <option value="">Change status</option>
                      {NEXT_STATUSES.map((s) => (
                        <option key={s} value={s}>{s}</option>
                      ))}
                    </select>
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