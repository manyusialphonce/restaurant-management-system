import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Menu as MenuIcon } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function Navbar({ onToggleSidebar }) {
  const { isAuthenticated, user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <button className="sidebar-toggle" onClick={onToggleSidebar} aria-label="Toggle navigation">
          <MenuIcon size={22} />
        </button>

        <Link to="/" className="brand">
          🍽️ Restaurant<span>MS</span>
        </Link>

        <div className="nav-auth">
          {isAuthenticated ? (
            <>
              <span className="user-chip">{user.fullName} · {user.role}</span>
              <button className="btn btn-ghost" onClick={handleLogout}>Logout</button>
            </>
          ) : (
            <>
              <Link className="btn btn-ghost" to="/login">Login</Link>
              <Link className="btn btn-primary" to="/register">Sign Up</Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
