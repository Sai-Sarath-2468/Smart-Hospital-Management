
import { Navigate, Outlet } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function ProtectedRoute({ allowedRoles = [] }) {
  const { user, loading, isAuthenticated } = useAuth();

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-slate-50">
        <div className="text-center">
          <div className="w-10 h-10 border-4 border-blue-600 border-t-transparent rounded-full animate-spin mx-auto" />
          <p className="mt-4 text-slate-600 font-medium">
            Verifying your account...
          </p>
        </div>
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (!allowedRoles.includes(user?.role)) {
    const roleRoutes = {
      SUPER_ADMIN: "/admin/dashboard",
      DOCTOR: "/doctor/dashboard",
      PATIENT: "/patient/dashboard",
    };

    return (
      <Navigate
        to={roleRoutes[user?.role] || "/login"}
        replace
      />
    );
  }

  return <Outlet />;
}
