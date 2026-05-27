import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { FaHeartbeat, FaSignOutAlt, FaUser } from 'react-icons/fa';

/**
 * Top navigation bar with user info and logout.
 */
const Navbar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar navbar-expand-lg arogya-navbar px-4 py-2" style={{ marginLeft: '260px' }}>
      <div className="container-fluid">
        {/* Brand */}
        <Link className="navbar-brand text-white fw-bold d-flex align-items-center gap-2" to="/dashboard">
          <FaHeartbeat size={24} />
          AROGYA
        </Link>

        {/* User info + logout */}
        <div className="d-flex align-items-center gap-3 ms-auto">
          <div className="d-flex align-items-center gap-2 text-white">
            <FaUser />
            <span className="fw-semibold">{user?.name}</span>
            <span className="badge bg-light text-primary">{user?.role}</span>
          </div>
          <button className="btn btn-outline-light btn-sm d-flex align-items-center gap-1" onClick={handleLogout}>
            <FaSignOutAlt /> Logout
          </button>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
