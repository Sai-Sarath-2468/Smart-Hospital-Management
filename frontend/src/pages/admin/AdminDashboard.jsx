
import { useEffect, useState } from "react";
import {
  Users,
  Stethoscope,
  CalendarDays,
  Building2,
  Clock,
  CheckCircle,
  XCircle,
  FileText,
  CreditCard,
  IndianRupee,
  CalendarOff,
  RefreshCw,
} from "lucide-react";

import DashboardLayout from "../../components/layout/DashboardLayout";
import StatCard from "../../components/common/StatCard";
import dashboardService from "../../services/dashboardService";

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const fetchDashboard = async () => {
    try {
      setError("");
      setLoading(true);

      const data = await dashboardService.getAdminDashboard();
      setStats(data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load dashboard statistics. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboard();
  }, []);

  const formatCurrency = (amount) =>
    new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 0,
    }).format(amount ?? 0);

  return (
    <DashboardLayout>
      <div className="mb-8 flex flex-wrap items-center justify-between gap-4">
        <div>
          <p className="text-sm font-medium text-blue-600">Overview</p>
          <h1 className="mt-1 text-2xl font-bold text-slate-900">
            Admin Dashboard
          </h1>
          <p className="mt-2 text-sm text-slate-500">
            Monitor your hospital's operations and performance.
          </p>
        </div>

        <button
          onClick={fetchDashboard}
          disabled={loading}
          className="flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
        >
          <RefreshCw size={16} className={loading ? "animate-spin" : ""} />
          Refresh
        </button>
      </div>

      {loading && (
        <div className="rounded-2xl border border-slate-200 bg-white p-10 text-center text-slate-500">
          Loading hospital statistics...
        </div>
      )}

      {!loading && error && (
        <div className="rounded-2xl border border-red-200 bg-red-50 p-5">
          <p className="font-medium text-red-700">{error}</p>
          <button
            onClick={fetchDashboard}
            className="mt-3 text-sm font-semibold text-red-700 underline"
          >
            Try again
          </button>
        </div>
      )}

      {!loading && stats && (
        <>
          <div className="mb-5 grid gap-5 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard
              title="Total Patients"
              value={stats.totalPatients}
              icon={Users}
              description="Registered patients"
              iconColor="text-blue-600"
              iconBg="bg-blue-50"
            />

            <StatCard
              title="Total Doctors"
              value={stats.totalDoctors}
              icon={Stethoscope}
              description="Registered doctors"
              iconColor="text-violet-600"
              iconBg="bg-violet-50"
            />

            <StatCard
              title="Departments"
              value={stats.totalDepartments}
              icon={Building2}
              description="Hospital departments"
              iconColor="text-emerald-600"
              iconBg="bg-emerald-50"
            />

            <StatCard
              title="Appointments"
              value={stats.totalAppointments}
              icon={CalendarDays}
              description="Total appointments"
              iconColor="text-orange-600"
              iconBg="bg-orange-50"
            />
          </div>

          <h2 className="mb-4 mt-8 text-lg font-bold text-slate-900">
            Appointment Overview
          </h2>

          <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard
              title="Pending"
              value={stats.pendingAppointments}
              icon={Clock}
              description="Awaiting action"
              iconColor="text-amber-600"
              iconBg="bg-amber-50"
            />

            <StatCard
              title="Confirmed"
              value={stats.confirmedAppointments}
              icon={CheckCircle}
              description="Confirmed appointments"
              iconColor="text-blue-600"
              iconBg="bg-blue-50"
            />

            <StatCard
              title="Completed"
              value={stats.completedAppointments}
              icon={CheckCircle}
              description="Completed appointments"
              iconColor="text-emerald-600"
              iconBg="bg-emerald-50"
            />

            <StatCard
              title="Cancelled"
              value={stats.cancelledAppointments}
              icon={XCircle}
              description="Cancelled appointments"
              iconColor="text-red-600"
              iconBg="bg-red-50"
            />
          </div>

          <h2 className="mb-4 mt-8 text-lg font-bold text-slate-900">
            Financial & Operational Summary
          </h2>

          <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard
              title="Total Prescriptions"
              value={stats.totalPrescriptions}
              icon={FileText}
              description="Prescriptions created"
              iconColor="text-indigo-600"
              iconBg="bg-indigo-50"
            />

            <StatCard
              title="Successful Payments"
              value={stats.successfulPayments}
              icon={CreditCard}
              description="Completed payments"
              iconColor="text-emerald-600"
              iconBg="bg-emerald-50"
            />

            <StatCard
              title="Pending Payments"
              value={stats.pendingPayments}
              icon={Clock}
              description="Awaiting payment"
              iconColor="text-amber-600"
              iconBg="bg-amber-50"
            />

            <StatCard
              title="Total Revenue"
              value={formatCurrency(stats.totalRevenue)}
              icon={IndianRupee}
              description="From successful payments"
              iconColor="text-green-600"
              iconBg="bg-green-50"
            />

            <StatCard
              title="Pending Leave Requests"
              value={stats.pendingLeaveRequests}
              icon={CalendarOff}
              description="Awaiting admin review"
              iconColor="text-amber-600"
              iconBg="bg-amber-50"
            />

            <StatCard
              title="Approved Leaves"
              value={stats.approvedLeaveRequests}
              icon={CalendarOff}
              description="Approved leave requests"
              iconColor="text-emerald-600"
              iconBg="bg-emerald-50"
            />
          </div>
        </>
      )}
    </DashboardLayout>
  );
}
