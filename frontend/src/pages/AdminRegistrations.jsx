import { useEffect, useState } from "react";
import {
  approveRegistration,
  getRegistrations,
  rejectRegistration,
} from "../services/adminService";
import { getErrorMessage } from "../utils/getErrorMessage";
import { formatDate } from "../utils/formatDate";
import StatusTabs from "../components/StatusTabs";

const STATUSES = ["PENDING", "APPROVED", "REJECTED"];

export default function AdminRegistrations() {
  const [status, setStatus] = useState("PENDING");
  const [rows, setRows] = useState(null);
  const [message, setMessage] = useState({ type: "", text: "" });
  const [reload, setReload] = useState(0);

  useEffect(() => {
    getRegistrations(status)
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
      await approveRegistration(id);
      setMessage({ type: "success", text: "Registration approved" });
      setReload((r) => r + 1);
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    }
  };

  const handleReject = async (id) => {
    const remark = window.prompt("Reason for rejection:");
    if (!remark || !remark.trim()) return;
    try {
      await rejectRegistration(id, remark.trim());
      setMessage({ type: "success", text: "Registration rejected" });
      setReload((r) => r + 1);
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    }
  };

  return (
    <div>
      <h2>Student Registrations</h2>
      <StatusTabs options={STATUSES} value={status} onChange={changeStatus} />

      {message.text && <div className={`alert ${message.type}`}>{message.text}</div>}

      <div className="card">
        {rows === null && <p>Loading...</p>}
        {rows && rows.length === 0 && <p className="muted">No {status.toLowerCase()} registrations</p>}
        {rows && rows.length > 0 && (
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Registered on</th>
                <th>Remark</th>
                {status === "PENDING" && <th>Actions</th>}
              </tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.id}>
                  <td>{r.fullName}</td>
                  <td>{r.email}</td>
                  <td>{formatDate(r.createdAt)}</td>
                  <td>{r.rejectionRemark || "-"}</td>
                  {status === "PENDING" && (
                    <td>
                      <div className="actions">
                        <button className="success" onClick={() => handleApprove(r.id)}>Approve</button>
                        <button className="danger" onClick={() => handleReject(r.id)}>Reject</button>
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