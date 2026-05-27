import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  FaHeartbeat, FaTachometerAlt, FaSmile, FaClipboardList,
  FaCalendarAlt, FaUsers, FaLeaf, FaComments, FaUserShield,
  FaRobot, FaUserCircle
} from 'react-icons/fa';

/**
 * Sidebar navigation — shows links based on user role.
 */
const Sidebar = () => {
  const { user, isAdmin, isCounselor } = useAuth();

  return (
    <div className="sidebar">
      {/* Logo */}
      <div className="text-center py-3 mb-2">
        <FaHeartbeat size={36} color="white" />
        <h5 className="text-white fw-bold mt-2 mb-0">AROGYA</h5>
        <small className="text-white-50">Mental Health Support</small>
      </div>

      <hr className="border-white-50 mx-3" />

      {/* Navigation Links */}
      <nav className="mt-2">
        <NavLink to="/dashboard" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
          <FaTachometerAlt /> Dashboard
        </NavLink>

        {/* USER & COUNSELOR links */}
        {!isAdmin() && (
          <>
            <NavLink to="/mood" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
              <FaSmile /> Mood Tracker
            </NavLink>
            <NavLink to="/assessment" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
              <FaClipboardList /> Assessment
            </NavLink>
            <NavLink to="/appointments" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
              <FaCalendarAlt /> Appointments
            </NavLink>
          </>
        )}

        <NavLink to="/counselors" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
          <FaUsers /> Counselors
        </NavLink>

        <NavLink to="/community" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
          <FaComments /> Community
        </NavLink>

        <NavLink to="/wellness" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
          <FaLeaf /> Wellness
        </NavLink>

        {/* ADMIN only */}
        {isAdmin() && (
          <NavLink to="/admin" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
            <FaUserShield /> Admin Panel
          </NavLink>
        )}

        {/* Chatbot — all roles */}
        <NavLink to="/chatbot" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
          <FaRobot /> AI Support Chat
        </NavLink>

        {/* Profile */}
        <NavLink to="/profile" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
          <FaUserCircle /> My Profile
        </NavLink>
      </nav>

      {/* User info at bottom */}
      <div className="position-absolute bottom-0 w-100 p-3">
        <div className="d-flex align-items-center gap-2 text-white-50">
          <div className="rounded-circle bg-white d-flex align-items-center justify-content-center"
               style={{ width: 36, height: 36, minWidth: 36 }}>
            <span className="text-primary fw-bold">{user?.name?.charAt(0)}</span>
          </div>
          <div>
            <div className="text-white fw-semibold small">{user?.name}</div>
            <div className="text-white-50" style={{ fontSize: '0.7rem' }}>{user?.role}</div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Sidebar;
