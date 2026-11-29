import { Navigate, Route, Routes } from 'react-router-dom';
import ProtectedRoute from './routes/ProtectedRoute';
import { pages } from './routes/config';
import AppLayout from './layouts/AppLayout';
import Login from './pages/auth/Login';
import { ForgotPassword, ResetPassword } from './pages/auth/Recovery';

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/forgot-password" element={<ForgotPassword />} />
      <Route path="/reset-password" element={<ResetPassword />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<AppLayout />}>
          <Route index element={<Navigate to="/dashboard" replace />} />
          {pages.map((p) => (
            <Route key={p.path} element={<ProtectedRoute roles={p.roles} />}>
              <Route path={p.path} element={p.element} />
            </Route>
          ))}
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
}
