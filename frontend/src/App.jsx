
import {
  BrowserRouter,
  Routes,
  Route,
  Navigate,
} from "react-router-dom";

import Login from "./pages/auth/Login";

import AdminDashboard from "./pages/admin/AdminDashboard";
import DoctorDashboard from "./pages/doctor/DoctorDashboard";
import PatientDashboard from "./pages/patient/PatientDashboard";

import ProtectedRoute from "./routes/ProtectedRoute";

import { useAuth } from "./context/AuthContext";

function HomeRedirect() {
  const { user, loading } = useAuth();

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        Loading...
      </div>
    );
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  const routes = {
    SUPER_ADMIN: "/admin/dashboard",
    DOCTOR: "/doctor/dashboard",
    PATIENT: "/patient/dashboard",
  };

  return <Navigate to={routes[user.role] || "/login"} replace />;
}

function App() {
  const { isAuthenticated, loading } = useAuth();

  return (
    <BrowserRouter>
      <Routes>
        <Route
          path="/"
          element={<HomeRedirect />}
        />

        <Route
          path="/login"
          element={
            loading ? (
              <div className="min-h-screen flex items-center justify-center">
                Loading...
              </div>
            ) : isAuthenticated ? (
              <HomeRedirect />
            ) : (
              <Login />
            )
          }
        />

        <Route element={<ProtectedRoute allowedRoles={["SUPER_ADMIN"]} />}>
          <Route
            path="/admin/dashboard"
            element={<AdminDashboard />}
          />
        </Route>

        <Route element={<ProtectedRoute allowedRoles={["DOCTOR"]} />}>
          <Route
            path="/doctor/dashboard"
            element={<DoctorDashboard />}
          />
        </Route>

        <Route element={<ProtectedRoute allowedRoles={["PATIENT"]} />}>
          <Route
            path="/patient/dashboard"
            element={<PatientDashboard />}
          />
        </Route>

        <Route path="*" element={<HomeRedirect />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
