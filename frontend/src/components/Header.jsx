import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import { ROUTE_PATHS } from '../constants';

export default function Header() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate(ROUTE_PATHS.LOGIN);
  };

  return (
    <header className="header">
      <span className="header-user">
        {user?.username} ({user?.role.replace('ROLE_', '')})
      </span>
      <button className="btn btn-secondary btn-sm" onClick={handleLogout}>
        Logout
      </button>
    </header>
  );
}
