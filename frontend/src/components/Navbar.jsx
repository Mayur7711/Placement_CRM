import { NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { ROLES } from "../constants/appConstants";
import { ADMIN_LINKS, STUDENT_LINKS } from "../constants/navLinks";

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const links = user.role === ROLES.ADMIN ? ADMIN_LINKS : STUDENT_LINKS;

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <nav className="navbar">
      <span className="brand">Placement CRM</span>

      <div className="nav-links">
        {links.map((link) => (
          <NavLink
            key={link.to}
            to={link.to}
            end={link.end}
            className={({ isActive }) => (isActive ? "active" : "")}
          >
            {link.label}
          </NavLink>
        ))}
      </div>

      <div className="nav-user">
        <span>{user.fullName}</span>
        <button className="small secondary" onClick={handleLogout}>Log out</button>
      </div>
    </nav>
  );
}