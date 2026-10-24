import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { applyToJob, getJob } from "../services/studentJobService";
import { getErrorMessage } from "../utils/getErrorMessage";
import { formatDate } from "../utils/formatDate";

export default function JobDetails() {
  const { id } = useParams();
  const [job, setJob] = useState(null);
  const [coverNote, setCoverNote] = useState("");
  const [message, setMessage] = useState({ type: "", text: "" });
  const [applying, setApplying] = useState(false);

  useEffect(() => {
    getJob(id)
      .then((res) => setJob(res.data))
      .catch((err) => setMessage({ type: "error", text: getErrorMessage(err) }));
  }, [id]);

  const handleApply = async () => {
    setApplying(true);
    setMessage({ type: "", text: "" });
    try {
      await applyToJob(id, coverNote);
      setJob({ ...job, alreadyApplied: true });
      setMessage({ type: "success", text: "Application submitted successfully" });
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    } finally {
      setApplying(false);
    }
  };

  if (!job) {
    return message.text ? <div className="alert error">{message.text}</div> : <p>Loading...</p>;
  }

  return (
    <div>
      <Link to="/student/jobs">Back to jobs</Link>

      <div className="card section">
        <h2>{job.title}</h2>
        <p className="muted">
          {job.company} | {job.location || "Location not set"}
        </p>
        <p>
          Package: {job.salaryPackage ?? "-"} LPA | Min CGPA: {job.minCgpa ?? "-"} | Vacancies:{" "}
          {job.vacancies} | Last date: {formatDate(job.lastDate)}
        </p>
        <p>
          <b>Required skills:</b> {job.requiredSkills || "-"}
        </p>
        <p>{job.description}</p>

        {job.eligible ? (
          <div className="alert success">{job.eligibilityMessage}</div>
        ) : (
          <div className="alert error">{job.eligibilityMessage}</div>
        )}
      </div>

      {message.text && <div className={`alert ${message.type}`}>{message.text}</div>}

      <div className="card section">
        <h4>Application form</h4>
        {job.alreadyApplied ? (
          <p>
            You have applied for this job. <Link to="/student/applications">Track your applications</Link>
          </p>
        ) : (
          <>
            <label>Cover note (optional)</label>
            <textarea
              rows="4"
              value={coverNote}
              onChange={(e) => setCoverNote(e.target.value)}
              placeholder="Why are you a good fit for this role?"
            />
            <button onClick={handleApply} disabled={!job.eligible || applying}>
              {applying ? "Submitting..." : "Apply now"}
            </button>
          </>
        )}
      </div>
    </div>
  );
}