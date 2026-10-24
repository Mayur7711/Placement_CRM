import { useEffect, useState } from "react";
import {
  getProfile,
  updateProfile,
  uploadResume,
  registerForPlacement,
} from "../services/studentService";
import { getErrorMessage } from "../utils/getErrorMessage";
import ProgressBar from "../components/ProgressBar";
import StatusBadge from "../components/StatusBadge";

const emptyForm = {
  phone: "", dateOfBirth: "", gender: "", address: "", college: "",
  course: "", branch: "", passingYear: "", cgpa: "", skills: "",
};

function toForm(p) {
  return {
    phone: p.phone ?? "",
    dateOfBirth: p.dateOfBirth ?? "",
    gender: p.gender ?? "",
    address: p.address ?? "",
    college: p.college ?? "",
    course: p.course ?? "",
    branch: p.branch ?? "",
    passingYear: p.passingYear ?? "",
    cgpa: p.cgpa ?? "",
    skills: p.skills ?? "",
  };
}

export default function StudentProfile() {
  const [profile, setProfile] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [message, setMessage] = useState({ type: "", text: "" });
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    getProfile()
      .then((res) => {
        setProfile(res.data);
        setForm(toForm(res.data));
      })
      .catch((err) => setMessage({ type: "error", text: getErrorMessage(err) }));
  }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setMessage({ type: "", text: "" });
    try {
      const payload = {
        ...form,
        dateOfBirth: form.dateOfBirth || null,
        passingYear: form.passingYear === "" ? null : Number(form.passingYear),
        cgpa: form.cgpa === "" ? null : Number(form.cgpa),
      };
      const res = await updateProfile(payload);
      setProfile(res.data);
      setMessage({ type: "success", text: "Profile saved" });
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    } finally {
      setSaving(false);
    }
  };

  const handleResume = async (e) => {
    const file = e.target.files[0];
    e.target.value = "";
    if (!file) return;

    if (file.type !== "application/pdf") {
      setMessage({ type: "error", text: "Only PDF files are allowed" });
      return;
    }
    if (file.size > 2 * 1024 * 1024) {
      setMessage({ type: "error", text: "File must be under 2 MB" });
      return;
    }
    try {
      const res = await uploadResume(file);
      setProfile(res.data);
      setMessage({ type: "success", text: "Resume uploaded" });
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    }
  };

  const handlePlacement = async () => {
    try {
      await registerForPlacement();
      const res = await getProfile();
      setProfile(res.data);
      setMessage({ type: "success", text: "Placement registration submitted. Waiting for admin approval." });
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    }
  };

  if (!profile) {
    return message.text ? <div className="alert error">{message.text}</div> : <p>Loading...</p>;
  }

  const canRegister =
    profile.completionPercentage === 100 &&
    (profile.placementStatus === "NOT_REGISTERED" || profile.placementStatus === "REJECTED");

  return (
    <div>
      <h2>My Profile</h2>

      <div className="card">
        <h4>Profile completion: {profile.completionPercentage}%</h4>
        <ProgressBar value={profile.completionPercentage} />
        <p className="muted">Fill every field and upload your resume to reach 100%.</p>
      </div>

      {message.text && <div className={`alert ${message.type}`}>{message.text}</div>}

      <form className="card section" onSubmit={handleSave}>
        <h4>Personal and academic details</h4>
        <div className="form-grid">
          <div>
            <label>Phone (10 digits)</label>
            <input name="phone" value={form.phone} onChange={handleChange} />
          </div>
          <div>
            <label>Date of birth</label>
            <input type="date" name="dateOfBirth" value={form.dateOfBirth} onChange={handleChange} />
          </div>
          <div>
            <label>Gender</label>
            <select name="gender" value={form.gender} onChange={handleChange}>
              <option value="">Select</option>
              <option value="Male">Male</option>
              <option value="Female">Female</option>
              <option value="Other">Other</option>
            </select>
          </div>
          <div>
            <label>College</label>
            <input name="college" value={form.college} onChange={handleChange} />
          </div>
          <div>
            <label>Course</label>
            <input name="course" value={form.course} onChange={handleChange} />
          </div>
          <div>
            <label>Branch</label>
            <input name="branch" value={form.branch} onChange={handleChange} />
          </div>
          <div>
            <label>Passing year</label>
            <input type="number" name="passingYear" value={form.passingYear} onChange={handleChange} />
          </div>
          <div>
            <label>CGPA (0 to 10)</label>
            <input type="number" step="0.01" name="cgpa" value={form.cgpa} onChange={handleChange} />
          </div>
        </div>

        <label>Address</label>
        <textarea name="address" rows="2" value={form.address} onChange={handleChange} />

        <label>Skills (separate with commas, for example: Java, Spring Boot, MySQL)</label>
        <textarea name="skills" rows="2" value={form.skills} onChange={handleChange} />

        <button type="submit" disabled={saving}>{saving ? "Saving..." : "Save profile"}</button>
      </form>

      <div className="card section">
        <h4>Resume (PDF, up to 2 MB)</h4>
        <p>
          Status:{" "}
          <StatusBadge status={profile.resumeUploaded ? "APPROVED" : "PENDING"} />{" "}
          {profile.resumeUploaded ? "Uploaded" : "Not uploaded"}
        </p>
        <input type="file" accept="application/pdf" onChange={handleResume} />
      </div>

      <div className="card section">
        <h4>Placement registration</h4>
        <p>
          Status: <StatusBadge status={profile.placementStatus} />
        </p>
        {profile.placementRemark && (
          <p className="muted">Admin remark: {profile.placementRemark}</p>
        )}
        <p className="muted">You can register once your profile is 100% complete.</p>
        <button onClick={handlePlacement} disabled={!canRegister}>
          Register for placement
        </button>
      </div>
    </div>
  );
}