import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import { ROUTE_PATHS } from './constants';
import Layout from './components/Layout';
import LoginPage from './pages/LoginPage';
import LocationsPage from './pages/LocationsPage';
import TransportationsPage from './pages/TransportationsPage';
import RoutesPage from './pages/RoutesPage';

function ProtectedRoute({ children }) {
  const { user } = useAuth();
  return user ? <>{children}</> : <Navigate to={ROUTE_PATHS.LOGIN} replace />;
}

function AdminRoute({ children }) {
  const { user, isAdmin } = useAuth();
  if (!user) return <Navigate to={ROUTE_PATHS.LOGIN} replace />;
  if (!isAdmin) return <Navigate to={ROUTE_PATHS.ROUTES} replace />;
  return <>{children}</>;
}

export default function App() {
  return (
    <Routes>
      <Route path={ROUTE_PATHS.LOGIN} element={<LoginPage />} />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route index element={<Navigate to={ROUTE_PATHS.ROUTES} replace />} />
        <Route
          path="locations"
          element={
            <AdminRoute>
              <LocationsPage />
            </AdminRoute>
          }
        />
        <Route
          path="transportations"
          element={
            <AdminRoute>
              <TransportationsPage />
            </AdminRoute>
          }
        />
        <Route path="routes" element={<RoutesPage />} />
      </Route>
      <Route path="*" element={<Navigate to={ROUTE_PATHS.ROUTES} replace />} />
    </Routes>
  );
}
