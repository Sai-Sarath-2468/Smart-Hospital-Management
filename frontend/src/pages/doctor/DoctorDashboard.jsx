
import DashboardLayout from "../../components/layout/DashboardLayout";

export default function DoctorDashboard() {
  return (
    <DashboardLayout>
      <div className="mb-8">
        <p className="text-sm font-medium text-blue-600">Overview</p>
        <h1 className="mt-1 text-2xl font-bold text-slate-900">
          Doctor Dashboard
        </h1>
        <p className="mt-2 text-sm text-slate-500">
          Manage your appointments, prescriptions and availability.
        </p>
      </div>
    </DashboardLayout>
  );
}
