
import DashboardLayout from "../../components/layout/DashboardLayout";

export default function PatientDashboard() {
  return (
    <DashboardLayout>
      <div className="mb-8">
        <p className="text-sm font-medium text-blue-600">Overview</p>
        <h1 className="mt-1 text-2xl font-bold text-slate-900">
          Patient Dashboard
        </h1>
        <p className="mt-2 text-sm text-slate-500">
          View your appointments, prescriptions and payment details.
        </p>
      </div>
    </DashboardLayout>
  );
}
