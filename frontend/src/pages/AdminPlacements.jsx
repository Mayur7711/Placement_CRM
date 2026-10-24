import { useEffect, useState } from "react";
import { approvePlacement, getPlacements, rejectPlacement } from "../services/adminService";
import { getErrorMessage } from "../utils/getErrorMessage";
import StatusTabs from "../components/StatusTabs";

const STATUSES = ["PENDING", "APPROVED", "REJECTED"];

export default function AdminPlacements() {
  const [status, setStatus] = useState("PENDING");
  const [rows, setRows] = useState(null);
  const [message, setMessage] = useState({ type: "", text: "" });
  const [reload, setReload] = useState(0);

  useEffect(() => {
    getPlacements(status)
      .then((res) => setRows(res.data))
      .catch((err) => {
        setRows([]);
        setMessage({ type: "error", text: getErrorMessage(err) });
      });
  }, [status, reload]);

  const changeStatus = (next) => {
    setRows(null);
    setMessage({ type: "", text: "" });
    setStatus(next);
  };

  const handleApprove = async (id) => {
    try {
      await approvePlacement(id);
      setMessage({ type: "success", text: "Placement registration approved" });
      setReload((r) => r + 1);
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    }
  };

  const handleReject = async (id) => {
    const remark = window.prompt("Reason for rejection:");
    if (!remark || !remark.trim()) return;
    try {
      await rejectPlacement(id, remark.trim());
      setMessage({ type: "success", text: "Placement registration rejected" });
      setReload((r) => r + 1);
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    }
  };

  return (
    <div>
      <h2>Placement Registrations</h2>
      <StatusTabs options={STATUSES} value={status} onChange={changeStatus} />

      {message.text && <div className={`alert ${message.type}`}>{message.text}</div>}

      <div className="card">
        {rows === null && <p>Loading...</p>}
        {rows && rows.length === 0 && <p className="muted">No {status.toLowerCase()} requests</p>}
        {rows && rows.length > 0 && (
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>College</th>
                <th>Branch</th>
                <th>CGPA</th>
                <th>Skills</th>
                <th>Profile</th>
                <th>Resume</th>
                <th>Remark</th>
                {status === "PENDING" && <th>Actions</th>}
              </tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.profileId}>
                  <td>{r.fullName}</td>
                  <td>{r.email}</td>
                  <td>{r.college || "-"}</td>
                  <td>{r.branch || "-"}</td>
                  <td>{r.cgpa ?? "-"}</td>
                  <td>{r.skills || "-"}</td>
                  <td>{r.completionPercentage}%</td>
                  <td>{r.resumeUploaded ? "Yes" : "No"}</td>
                  <td>{r.placementRemark || "-"}</td>
                  {status === "PENDING" && (
                    <td>
                      <div className="actions">
                        <button className="success" onClick={() => handleApprove(r.profileId)}>Approve</button>
                        <button className="danger" onClick={() => handleReject(r.profileId)}>Reject</button>
                      </div>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}