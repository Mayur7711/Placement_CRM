import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { createJob, getAdminJob, updateJob } from "../services/adminJobService";
import { getErrorMessage } from "../utils/getErrorMessage";

const emptyForm = {
  title: "", company: "", description: "", location: "",
  salaryPackage: "", minCgpa: "", requiredSkills: "", vacancies: "", lastDate: "",
};

function toForm(job) {
  return {
    title: job.title ?? "",
    company: job.company ?? "",
    description: job.description ?? "",
    location: job.location ?? "",
    salaryPackage: job.salaryPackage ?? "",
    minCgpa: job.minCgpa ?? "",
    requiredSkills: job.requiredSkills ?? "",
    vacancies: job.vacancies ?? "",
    lastDate: job.lastDate ?? "",
  };
}

export default function AdminJobForm() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [form, setForm] = useState(emptyForm);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!id) return;
    getAdminJob(id)
      .then((res) => setForm(toForm(res.data)))
      .catch((err) => setError(getErrorMessage(err)));
  }, [id]);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSaving(true);
    try {
      const payload = {
        ...form,
        salaryPackage: form.salaryPackage === "" ? null : Number(form.salaryPackage),
        minCgpa: form.minCgpa === "" ? null : Number(form.minCgpa),
        vacancies: form.vacancies === "" ? null : Number(form.vacancies),
        lastDate: form.lastDate || null,
      };
      if (id) {
        await updateJob(id, payload);
      } else {
        await createJob(payload);
      }
      navigate("/admin/jobs");
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div>
      <Link to="/admin/jobs">Back to jobs</Link>
      <h2>{id ? "Edit job" : "Create job"}</h2>

      {error && <div className="alert error">{error}</div>}

      <form className="card" onSubmit={handleSubmit}>
        <div className="form-grid">
          <div>
            <label>Job title</label>
            <input name="title" value={form.title} onChange={handleChange} required />
          </div>
          <div>
            <label>Company</label>
            <input name="company" value={form.company} onChange={handleChange} required />
          </div>
          <div>
            <label>Location</label>
            <input name="location" value={form.location} onChange={handleChange} />
          </div>
          <div>
            <label>Package (LPA)</label>
            <input type="number" step="0.1" name="salaryPackage" value={form.salaryPackage} onChange={handleChange} />
          </div>
          <div>
            <label>Minimum CGPA</label>
            <input type="number" step="0.1" name="minCgpa" value={form.minCgpa} onChange={handleChange} />
          </div>
          <div>
            <label>Vacancies</label>
            <input type="number" name="vacancies" value={form.vacancies} onChange={handleChange} required />
          </div>
          <div>
            <label>Last date to apply</label>
            <input type="date" name="lastDate" value={form.lastDate} onChange={handleChange} required />
          </div>
        </div>

        <label>Required skills (separate with commas)</label>
        <input name="requiredSkills" value={form.requiredSkills} onChange={handleChange} />

        <label>Description</label>
        <textarea name="description" rows="5" value={form.description} onChange={handleChange} />

        <button type="submit" disabled={saving}>
          {saving ? "Saving..." : id ? "Update job" : "Create job (saved as draft)"}
        </button>
      </form>
    </div>
  );
}