
import { useEffect, useState } from "react";
import {
  Users,
  Stethoscope,
  CalendarDays,
  Building2,
  Clock,
  CheckCircle2,
  XCircle,
  FileText,
  CreditCard,
  IndianRupee,
  CalendarCheck,
  RefreshCw,
  TrendingUp,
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
      setLoading(true);
      setError("");

      const data = await dashboardService.getAdminDashboard();
      setStats(data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load dashboard information."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboard();
  }, []);

  const currency = (amount) =>
    new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 0,
    }).format(amount ?? 0);

  const appointmentStatuses = [
    {
      label: "Pending",
      value: stats?.pendingAppointments ?? 0,
      color: "bg-amber-500",
      icon: Clock,
    },
    {
      label: "Confirmed",
      value: stats?.confirmedAppointments ?? 0,
      color: "bg-blue-500",
      icon: CalendarCheck,
    },
    {
      label: "Completed",
      value: stats?.completedAppointments ?? 0,
      color: "bg-emerald-500",
      icon: CheckCircle2,
    },
    {
      label: "Cancelled",
      value: stats?.cancelledAppointments ?? 0,
      color: "bg-red-500",
      icon: XCircle,
    },
  ];

  const totalAppointments = stats?.totalAppointments ?? 0;

  return (
    <DashboardLayout>
      {/* Page heading */}
      <div className="mb-8 flex flex-wrap items-center justify-between gap-4">
        <div>
          <p className="text-sm font-semibold text-blue-600">
            HOSPITAL OVERVIEW
          </p>
          <h1 className="mt-1 text-2xl font-bold text-slate-900 sm:text-3xl">
            Dashboard
          </h1>
          <p className="mt-2 text-sm text-slate-500">
            Welcome to your hospital administration workspace.
          </p>
        </div>

        <button
          onClick={fetchDashboard}
          disabled={loading}
          className="flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-semibold text-slate-700 shadow-sm hover:bg-slate-50 disabled:opacity-50"
        >
          <RefreshCw
            size={16}
            className={loading ? "animate-spin" : ""}
          />
          Refresh
        </button>
      </div>

      {/* Loading */}
      {loading && (
        <div className="rounded-2xl border border-slate-200 bg-white p-12 text-center">
          <RefreshCw className="mx-auto mb-3 animate-spin text-blue-600" />
          <p className="text-sm text-slate-500">
            Loading dashboard statistics...
          </p>
        </div>
      )}

      {/* Error */}
      {!loading && error && (
        <div className="rounded-xl border border-red-200 bg-red-50 p-5">
          <p className="font-semibold text-red-700">{error}</p>
          <button
            onClick={fetchDashboard}
            className="mt-3 text-sm font-semibold text-red-700 underline"
          >
            Retry
          </button>
        </div>
      )}

      {/* Dashboard content */}
      {!loading && stats && (
        <>
          {/* Primary statistics */}
          <div className="mb-8 grid gap-5 sm:grid-cols-2 xl:grid-cols-4">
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
              description="Active hospital departments"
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

          {/* Appointment overview */}
          <div className="mb-8 grid gap-6 xl:grid-cols-3">
            <div className="rounded-2xl border border-slate-200 bg-white p-6 xl:col-span-2">
              <div className="mb-6 flex items-center justify-between">
                <div>
                  <h2 className="text-lg font-bold text-slate-900">
                    Appointment Overview
                  </h2>
                  <p className="mt-1 text-sm text-slate-500">
                    Current appointment status distribution
                  </p>
                </div>

                <div className="rounded-xl bg-blue-50 p-3 text-blue-600">
                  <CalendarDays size={21} />
                </div>
              </div>

              <div className="mb-6">
                <p className="text-3xl font-bold text-slate-900">
                  {totalAppointments}
                </p>
                <p className="text-sm text-slate-500">
                  Total appointments recorded
                </p>
              </div>

              <div className="mb-6 flex h-3 overflow-hidden rounded-full bg-slate-100">
                {appointmentStatuses.map((item) => (
                  <div
                    key={item.label}
                    className={item.color}
                    style={{
                      width: totalAppointments
                        ? `${(item.value / totalAppointments) * 100}%`
                        : "0%",
                    }}
                    title={`${item.label}: ${item.value}`}
                  />
                ))}
              </div>

              <div className="grid gap-4 sm:grid-cols-2">
                {appointmentStatuses.map((item) => {
                  const Icon = item.icon;

                  return (
                    <div
                      key={item.label}
                      className="flex items-center justify-between rounded-xl bg-slate-50 p-4"
                    >
                      <div className="flex items-center gap-3">
                        <div className={`rounded-lg p-2 text-white ${item.color}`}>
                          <Icon size={17} />
                        </div>
                        <span className="text-sm font-medium text-slate-600">
                          {item.label}
                        </span>
                      </div>

                      <span className="text-xl font-bold text-slate-900">
                        {item.value}
                      </span>
                    </div>
                  );
                })}
              </div>
            </div>

            {/* Revenue card */}
            <div className="rounded-2xl bg-gradient-to-br from-blue-700 to-indigo-800 p-6 text-white shadow-sm">
              <div className="flex items-center justify-between">
                <div className="rounded-xl bg-white/15 p-3">
                  <IndianRupee size={22} />
                </div>
                <TrendingUp size={22} className="text-blue-200" />
              </div>

              <p className="mt-8 text-sm font-medium text-blue-100">
                Total Revenue
              </p>

              <h2 className="mt-2 break-words text-3xl font-bold">
                {currency(stats.totalRevenue)}
              </h2>

              <p className="mt-3 text-sm text-blue-100">
                Based on successful payments
              </p>

              <div className="mt-8 border-t border-white/20 pt-5">
                <div className="flex items-center justify-between">
                  <span className="text-sm text-blue-100">
                    Successful payments
                  </span>
                  <span className="font-bold">
                    {stats.successfulPayments ?? 0}
                  </span>
                </div>

                <div className="mt-4 flex items-center justify-between">
                  <span className="text-sm text-blue-100">
                    Pending payments
                  </span>
                  <span className="font-bold">
                    {stats.pendingPayments ?? 0}
                  </span>
                </div>
              </div>
            </div>
          </div>

          {/* Operational summary */}
          <h2 className="mb-4 text-lg font-bold text-slate-900">
            Operational Summary
          </h2>

          <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard
              title="Prescriptions"
              value={stats.totalPrescriptions}
              icon={FileText}
              description="Total prescriptions created"
              iconColor="text-indigo-600"
              iconBg="bg-indigo-50"
            />

            <StatCard
              title="Successful Payments"
              value={stats.successfulPayments}
              icon={CreditCard}
              description="Completed transactions"
              iconColor="text-emerald-600"
              iconBg="bg-emerald-50"
            />

            <StatCard
              title="Pending Leaves"
              value={stats.pendingLeaveRequests}
              icon={Clock}
              description="Awaiting admin approval"
              iconColor="text-amber-600"
              iconBg="bg-amber-50"
            />

            <StatCard
              title="Approved Leaves"
              value={stats.approvedLeaveRequests}
              icon={CalendarCheck}
              description="Approved leave requests"
              iconColor="text-green-600"
              iconBg="bg-green-50"
            />
          </div>
        </>
      )}
    </DashboardLayout>
  );
}
