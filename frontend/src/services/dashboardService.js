
import axiosClient from "../api/axiosClient";

const dashboardService = {
  getAdminDashboard: async () => {
    const response = await axiosClient.get("/dashboard/admin");
    return response.data;
  },

  getDoctorDashboard: async () => {
    const response = await axiosClient.get("/dashboard/doctor");
    return response.data;
  },

  getPatientDashboard: async () => {
    const response = await axiosClient.get("/dashboard/patient");
    return response.data;
  },
};

export default dashboardService;
