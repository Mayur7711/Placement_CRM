import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider, useAuth } from "./context/AuthContext";
import ProtectedRoute from "./routes/ProtectedRoute";
import Layout from "./components/Layout";
import Login from "./pages/Login";
import Register from "./pages/Register";
import StudentDashboard from "./pages/StudentDashboard";
import StudentProfile from "./pages/StudentProfile";
import StudentJobs from "./pages/StudentJobs";
import JobDetails from "./pages/JobDetails";
import MyApplications from "./pages/MyApplications";
import Notifications from "./pages/Notifications";
import AdminDashboard from "./pages/AdminDashboard";
import AdminRegistrations from "./pages/AdminRegistrations";
import AdminPlacements from "./pages/AdminPlacements";
import AdminJobs from "./pages/AdminJobs";
import AdminJobForm from "./pages/AdminJobForm";
import AdminApplicants from "./pages/AdminApplicants";
import { ROLES } from "./constants/appConstants";

function Home() {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  return <Navigate to={user.role === ROLES.ADMIN ? "/admin" : "/student"} replace />;
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          <Route
            element={
              <ProtectedRoute role={ROLES.STUDENT}>
                <Layout />
              </ProtectedRoute>
            }
          >
            <Route path="/student" element={<StudentDashboard />} />
            <Route path="/student/profile" element={<StudentProfile />} />
            <Route path="/student/jobs" element={<StudentJobs />} />
            <Route path="/student/jobs/:id" element={<JobDetails />} />
            <Route path="/student/applications" element={<MyApplications />} />
            <Route path="/student/notifications" element={<Notifications />} />
          </Route>

          <Route
            element={
              <ProtectedRoute role={ROLES.ADMIN}>
                <Layout />
              </ProtectedRoute>
            }
          >
            <Route path="/admin" element={<AdminDashboard />} />
            <Route path="/admin/registrations" element={<AdminRegistrations />} />
            <Route path="/admin/placements" element={<AdminPlacements />} />
            <Route path="/admin/jobs" element={<AdminJobs />} />
            <Route path="/admin/jobs/new" element={<AdminJobForm />} />
            <Route path="/admin/jobs/:id/edit" element={<AdminJobForm />} />
            <Route path="/admin/jobs/:id/applicants" element={<AdminApplicants />} />
          </Route>
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}