import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { ROUTE_PATHS } from '../constants';

export default function Sidebar() {
  const { isAdmin } = useAuth();

  return (
    <aside className="sidebar">
      <div className="sidebar-brand">Flight Routes</div>
      <nav>
        {isAdmin && (
          <>
            <NavLink to={ROUTE_PATHS.LOCATIONS} className={({ isActive }) => (isActive ? 'active' : '')}>
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 1118 0z"/><circle cx="12" cy="10" r="3"/></svg>
              <span>Locations</span>
            </NavLink>
            <NavLink to={ROUTE_PATHS.TRANSPORTATIONS} className={({ isActive }) => (isActive ? 'active' : '')}>
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M5 17H4a2 2 0 01-2-2V5a2 2 0 012-2h16a2 2 0 012 2v10a2 2 0 01-2 2h-1"/><polygon points="12 15 17 21 7 21 12 15"/></svg>
              <span>Transportations</span>
            </NavLink>
          </>
        )}
        <NavLink to={ROUTE_PATHS.ROUTES} className={({ isActive }) => (isActive ? 'active' : '')}>
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><polyline points="22 12 18 12 15 21 9 3 6 12 2 12"/></svg>
          <span>Routes</span>
        </NavLink>
      </nav>
    </aside>
  );
}
