import { useState } from "react";
import { Link } from "react-router-dom";
import { registerUser } from "../services/authService";
import { getErrorMessage } from "../utils/getErrorMessage";

export default function Register() {
  const [form, setForm] = useState({ fullName: "", email: "", password: "", confirm: "" });
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");

    if (form.password !== form.confirm) {
      setError("Passwords do not match");
      return;
    }

    setLoading(true);
    try {
      const { fullName, email, password } = form;
      const res = await registerUser({ fullName, email, password });
      setSuccess(res.data.message);
      setForm({ fullName: "", email: "", password: "", confirm: "" });
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <form className="card auth-card" onSubmit={handleSubmit}>
        <h2>Student Registration</h2>
        <p className="muted">Create your account</p>

        {error && <div className="alert error">{error}</div>}
        {success && <div className="alert success">{success}</div>}

        <label>Full name</label>
        <input name="fullName" value={form.fullName} onChange={handleChange} required />

        <label>Email</label>
        <input type="email" name="email" value={form.email} onChange={handleChange} required />

        <label>Password (min 6 characters)</label>
        <input type="password" name="password" value={form.password} onChange={handleChange} required />

        <label>Confirm password</label>
        <input type="password" name="confirm" value={form.confirm} onChange={handleChange} required />

        <button type="submit" disabled={loading}>
          {loading ? "Registering..." : "Register"}
        </button>

        <p className="muted">
          Already registered? <Link to="/login">Log in</Link>
        </p>
      </form>
    </div>
  );
}