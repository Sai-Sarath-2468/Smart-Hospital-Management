
import { NavLink, useNavigate } from "react-router-dom";
import {
  Activity,
  LayoutDashboard,
  Users,
  Stethoscope,
  CalendarDays,
  Building2,
  FileText,
  CreditCard,
  CalendarOff,
  UserRound,
  LogOut,
  X,
} from "lucide-react";
import { useAuth } from "../../context/AuthContext";

const menuByRole = {
  SUPER_ADMIN: [
    { label: "Dashboard", path: "/admin/dashboard", icon: LayoutDashboard },
    { label: "Patients", icon: Users },
    { label: "Doctors", icon: Stethoscope },
    { label: "Departments", icon: Building2 },
    { label: "Appointments", icon: CalendarDays },
    { label: "Prescriptions", icon: FileText },
    { label: "Payments", icon: CreditCard },
    { label: "Leave Requests", icon: CalendarOff },
  ],
  DOCTOR: [
    { label: "Dashboard", path: "/doctor/dashboard", icon: LayoutDashboard },
    { label: "My Appointments", icon: CalendarDays },
    { label: "Prescriptions", icon: FileText },
    { label: "Leave Management", icon: CalendarOff },
    { label: "My Profile", icon: UserRound },
  ],
  PATIENT: [
    { label: "Dashboard", path: "/patient/dashboard", icon: LayoutDashboard },
    { label: "Find Doctors", icon: Stethoscope },
    { label: "My Appointments", icon: CalendarDays },
    { label: "Prescriptions", icon: FileText },
    { label: "Payments", icon: CreditCard },
    { label: "My Profile", icon: UserRound },
  ],
};

export default function Sidebar({ isOpen, onClose }) {
  const { user, role, logout } = useAuth();
  const navigate = useNavigate();
  const menuItems = menuByRole[role] || [];

  const handleLogout = () => {
    logout();
    navigate("/login", { replace: true });
  };

  return (
    <>
      {isOpen && (
        <button
          type="button"
          aria-label="Close navigation menu"
          onClick={onClose}
          className="fixed inset-0 z-40 bg-slate-950/50 lg:hidden"
        />
      )}

      <aside
        className={`fixed inset-y-0 left-0 z-50 flex w-72 flex-col border-r border-slate-200 bg-white transition-transform duration-300 lg:translate-x-0 ${
          isOpen ? "translate-x-0" : "-translate-x-full"
        }`}
      >
        <div className="flex h-20 items-center justify-between border-b border-slate-100 px-6">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-blue-600 text-white">
              <Activity size={22} />
            </div>
            <div>
              <h1 className="text-lg font-bold text-slate-900">MediCare</h1>
              <p className="text-xs text-slate-500">Hospital Management</p>
            </div>
          </div>

          <button
            type="button"
            onClick={onClose}
            className="rounded-lg p-2 text-slate-500 hover:bg-slate-100 lg:hidden"
          >
            <X size={20} />
          </button>
        </div>

        <div className="px-5 py-5">
          <p className="mb-3 px-2 text-xs font-semibold uppercase tracking-wider text-slate-400">
            Main menu
          </p>

          <nav className="space-y-1">
            {menuItems.map((item) => {
              const Icon = item.icon;

              if (!item.path) {
                return (
                  <div
                    key={item.label}
                    title="This section will be added in a later step"
                    className="flex cursor-not-allowed items-center justify-between rounded-xl px-3 py-3 text-sm text-slate-400"
                  >
                    <span className="flex items-center gap-3">
                      <Icon size={19} />
                      {item.label}
                    </span>
                    <span className="text-[10px] font-medium uppercase">Soon</span>
                  </div>
                );
              }

              return (
                <NavLink
                  key={item.path}
                  to={item.path}
                  onClick={onClose}
                  className={({ isActive }) =>
                    `flex items-center gap-3 rounded-xl px-3 py-3 text-sm font-medium transition ${
                      isActive
                        ? "bg-blue-50 text-blue-700"
                        : "text-slate-600 hover:bg-slate-50 hover:text-slate-900"
                    }`
                  }
                >
                  <Icon size={19} />
                  {item.label}
                </NavLink>
              );
            })}
          </nav>
        </div>

        <div className="mt-auto border-t border-slate-100 p-5">
          <div className="mb-4 flex items-center gap-3 rounded-xl bg-slate-50 p-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-full bg-blue-100 font-semibold text-blue-700">
              {(user?.fullName || user?.email || "U").charAt(0).toUpperCase()}
            </div>
            <div className="min-w-0">
              <p className="truncate text-sm font-semibold text-slate-800">
                {user?.fullName || "Hospital User"}
              </p>
              <p className="truncate text-xs text-slate-500">{role?.replace("_", " ")}</p>
            </div>
          </div>

          <button
            type="button"
            onClick={handleLogout}
            className="flex w-full items-center gap-3 rounded-xl px-3 py-3 text-sm font-medium text-red-600 hover:bg-red-50"
          >
            <LogOut size={19} />
            Sign out
          </button>
        </div>
      </aside>
    </>
  );
}
