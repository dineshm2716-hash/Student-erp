import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Loading } from '../components/ui';

/** Blocks the page for anonymous users and for roles that are not allowed. (The backend enforces the same rules.) */
export default function ProtectedRoute({ roles }) {
  const { user, loading } = useAuth();
  const loc = useLocation();
  if (loading) return <Loading full />;
  if (!user) return <Navigate to="/login" replace state={{ from: loc }} />;
  if (roles && !roles.some((r) => user.roles.includes(r))) return <Navigate to="/dashboard" replace />;
  return <Outlet />;
}
