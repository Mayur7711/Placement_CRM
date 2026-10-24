import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { searchJobs } from "../services/studentJobService";
import { getErrorMessage } from "../utils/getErrorMessage";
import { formatDate } from "../utils/formatDate";

const emptyFilters = { keyword: "", location: "", company: "", minPackage: "" };

function cleanParams(filters) {
  const params = {};
  Object.entries(filters).forEach(([key, value]) => {
    if (value !== "") params[key] = value;
  });
  return params;
}

export default function StudentJobs() {
  const [filters, setFilters] = useState(emptyFilters);
  const [jobs, setJobs] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    searchJobs({})
      .then((res) => setJobs(res.data))
      .catch((err) => {
        setJobs([]);
        setError(getErrorMessage(err));
      });
  }, []);

  const handleChange = (e) => setFilters({ ...filters, [e.target.name]: e.target.value });

  const runSearch = (f) => {
    setError("");
    searchJobs(cleanParams(f))
      .then((res) => setJobs(res.data))
      .catch((err) => {
        setJobs([]);
        setError(getErrorMessage(err));
      });
  };

  const handleSearch = (e) => {
    e.preventDefault();
    runSearch(filters);
  };

  const handleClear = () => {
    setFilters(emptyFilters);
    runSearch(emptyFilters);
  };

  return (
    <div>
      <h2>Job Openings</h2>

      <form className="card filters" onSubmit={handleSearch}>
        <div>
          <label>Keyword</label>
          <input name="keyword" placeholder="Title, skill..." value={filters.keyword} onChange={handleChange} />
        </div>
        <div>
          <label>Location</label>
          <input name="location" value={filters.location} onChange={handleChange} />
        </div>
        <div>
          <label>Company</label>
          <input name="company" value={filters.company} onChange={handleChange} />
        </div>
        <div>
          <label>Min package (LPA)</label>
          <input type="number" step="0.1" name="minPackage" value={filters.minPackage} onChange={handleChange} />
        </div>
        <button type="submit">Search</button>
        <button type="button" className="secondary" onClick={handleClear}>Clear</button>
      </form>

      {error && (
        <div className="alert error">
          {error} <Link to="/student/profile">Go to my profile</Link>
        </div>
      )}

      {jobs === null && <p>Loading...</p>}
      {jobs && jobs.length === 0 && !error && <p className="muted">No jobs found</p>}

      {jobs &&
        jobs.map((job) => (
          <div className="card job-card" key={job.id}>
            <div className="row-between">
              <div>
                <h3>{job.title}</h3>
                <p className="muted">
                  {job.company} | {job.location || "Location not set"}
                </p>
              </div>
              <div>
                {job.alreadyApplied ? (
                  <span className="badge badge-APPLIED">APPLIED</span>
                ) : job.eligible ? (
                  <span className="badge badge-APPROVED">ELIGIBLE</span>
                ) : (
                  <span className="badge badge-REJECTED">NOT ELIGIBLE</span>
                )}
              </div>
            </div>

            <p>
              Package: {job.salaryPackage ?? "-"} LPA | Min CGPA: {job.minCgpa ?? "-"} | Vacancies:{" "}
              {job.vacancies} | Last date: {formatDate(job.lastDate)}
            </p>
            <p className="muted">Skills: {job.requiredSkills || "-"}</p>
            {!job.eligible && <p className="muted">Reason: {job.eligibilityMessage}</p>}

            <Link to={`/student/jobs/${job.id}`}>View details</Link>
          </div>
        ))}
    </div>
  );
}