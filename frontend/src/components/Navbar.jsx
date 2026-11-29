import React from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const homePath = user?.role === 'ADMIN' ? '/admin/dashboard' : '/student/dashboard';

  return (
    <header className="navbar">
      <div className="container navbar-inner">
        <Link to={isAuthenticated ? homePath : '/login'} className="brand">
          <span className="brand-mark">SC</span>
          <span>SkillConnect</span>
        </Link>

        <nav className="nav-links">
          {isAuthenticated && user?.role === 'STUDENT' && (
            <>
              <NavLink to="/student/dashboard" className="nav-link">
                Dashboard
              </NavLink>
              <NavLink to="/courses" className="nav-link">
                Courses
              </NavLink>
              <NavLink to="/my-enrollments" className="nav-link">
                My Enrollments
              </NavLink>
            </>
          )}

          {isAuthenticated && user?.role === 'ADMIN' && (
            <>
              <NavLink to="/admin/dashboard" className="nav-link">
                Admin Dashboard
              </NavLink>
              <NavLink to="/admin/courses/new" className="nav-link">
                Add Course
              </NavLink>
              <NavLink to="/courses" className="nav-link">
                View Catalog
              </NavLink>
            </>
          )}

          {!isAuthenticated && (
            <>
              <NavLink to="/login" className="nav-link">
                Login
              </NavLink>
              <NavLink to="/register" className="nav-link">
                Student Register
              </NavLink>
            </>
          )}
        </nav>

        {isAuthenticated && (
          <div className="nav-user">
            <span className="user-chip">
              {user.name} <span className="role-pill">{user.role}</span>
            </span>
            <button type="button" onClick={handleLogout} className="btn btn-outline btn-sm">
              Logout
            </button>
          </div>
        )}
      </div>
    </header>
  );
}
