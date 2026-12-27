
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Eye, EyeOff, HeartPulse, LockKeyhole, Mail } from "lucide-react";

import { useAuth } from "../../context/AuthContext";

export default function Login() {
  const navigate = useNavigate();
  const { login } = useAuth();

  const [formData, setFormData] = useState({
    email: "",
    password: "",
  });

  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleChange = (e) => {
    const { name, value } = e.target;

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    if (!formData.email.trim() || !formData.password) {
      setError("Please enter your email and password.");
      return;
    }

    try {
      setLoading(true);

      const user = await login({
        email: formData.email.trim(),
        password: formData.password,
      });

      const roleRoutes = {
        SUPER_ADMIN: "/admin/dashboard",
        DOCTOR: "/doctor/dashboard",
        PATIENT: "/patient/dashboard",
      };

      const destination = roleRoutes[user?.role];

      if (!destination) {
        throw new Error("Your account has an unsupported role.");
      }

      navigate(destination, { replace: true });

    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.message ||
        "Login failed. Please check your credentials."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-50 flex">

      {/* Left branding section */}
      <div className="hidden lg:flex lg:w-1/2 bg-gradient-to-br from-blue-950 via-blue-900 to-cyan-900 text-white p-14 flex-col justify-between">

        <div className="flex items-center gap-3">
          <div className="bg-white/15 p-3 rounded-xl">
            <HeartPulse size={30} />
          </div>

          <div>
            <h1 className="text-2xl font-bold">
              Smart Hospital
            </h1>
            <p className="text-blue-200 text-sm">
              Management System
            </p>
          </div>
        </div>

        <div className="max-w-lg">
          <p className="text-cyan-300 font-semibold mb-4">
            SMART HEALTHCARE. BETTER CARE.
          </p>

          <h2 className="text-5xl font-bold leading-tight mb-6">
            Healthcare management, simplified.
          </h2>

          <p className="text-blue-100 text-lg leading-relaxed">
            A unified platform for managing patients,
            doctors, appointments and hospital operations.
          </p>
        </div>

        <p className="text-blue-200 text-sm">
          © {new Date().getFullYear()} Smart Hospital Management System
        </p>
      </div>

      {/* Login section */}
      <div className="flex-1 flex items-center justify-center px-6 py-12">

        <div className="w-full max-w-md">

          <div className="lg:hidden flex items-center justify-center gap-2 mb-10">
            <HeartPulse className="text-blue-700" size={32} />
            <span className="text-xl font-bold text-slate-900">
              Smart Hospital
            </span>
          </div>

          <div className="mb-8">
            <p className="text-blue-700 font-semibold text-sm mb-2">
              WELCOME BACK
            </p>

            <h2 className="text-3xl font-bold text-slate-900">
              Sign in to your account
            </h2>

            <p className="text-slate-500 mt-2">
              Enter your credentials to access your dashboard.
            </p>
          </div>

          {error && (
            <div
              role="alert"
              className="mb-5 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
            >
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-5">

            {/* Email */}
            <div>
              <label
                htmlFor="email"
                className="block text-sm font-medium text-slate-700 mb-2"
              >
                Email address
              </label>

              <div className="relative">
                <Mail
                  size={19}
                  className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
                />

                <input
                  id="email"
                  name="email"
                  type="email"
                  autoComplete="email"
                  placeholder="you@example.com"
                  value={formData.email}
                  onChange={handleChange}
                  required
                  className="w-full rounded-xl border border-slate-200 bg-white py-3 pl-11 pr-4 outline-none transition focus:border-blue-600 focus:ring-2 focus:ring-blue-100"
                />
              </div>
            </div>

            {/* Password */}
            <div>
              <div className="flex justify-between mb-2">
                <label
                  htmlFor="password"
                  className="text-sm font-medium text-slate-700"
                >
                  Password
                </label>
              </div>

              <div className="relative">
                <LockKeyhole
                  size={19}
                  className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
                />

                <input
                  id="password"
                  name="password"
                  type={showPassword ? "text" : "password"}
                  autoComplete="current-password"
                  placeholder="Enter your password"
                  value={formData.password}
                  onChange={handleChange}
                  required
                  className="w-full rounded-xl border border-slate-200 bg-white py-3 pl-11 pr-12 outline-none transition focus:border-blue-600 focus:ring-2 focus:ring-blue-100"
                />

                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-700"
                  aria-label={showPassword ? "Hide password" : "Show password"}
                >
                  {showPassword ? (
                    <EyeOff size={19} />
                  ) : (
                    <Eye size={19} />
                  )}
                </button>
              </div>
            </div>

            {/* Submit */}
            <button
              type="submit"
              disabled={loading}
              className="w-full rounded-xl bg-blue-700 py-3.5 font-semibold text-white transition hover:bg-blue-800 disabled:cursor-not-allowed disabled:opacity-60"
            >
              {loading ? "Signing in..." : "Sign In"}
            </button>

          </form>

          <p className="mt-8 text-center text-sm text-slate-500">
            New patient?{" "}
            <Link
              to="/register"
              className="font-semibold text-blue-700 hover:text-blue-900"
            >
              Create an account
            </Link>
          </p>

          <p className="mt-8 text-center text-xs text-slate-400">
            Secure access · Smart Hospital Management System
          </p>

        </div>
      </div>
    </div>
  );
}
