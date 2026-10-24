import axiosClient from "./axiosClient";

export const getAdminDashboard = () => axiosClient.get("/admin/dashboard");

export const getRegistrations = (status) =>
  axiosClient.get("/admin/registrations", { params: { status } });
export const approveRegistration = (id) => axiosClient.put(`/admin/registrations/${id}/approve`);
export const rejectRegistration = (id, remark) =>
  axiosClient.put(`/admin/registrations/${id}/reject`, { remark });

export const getPlacements = (status) =>
  axiosClient.get("/admin/placements", { params: { status } });
export const approvePlacement = (id) => axiosClient.put(`/admin/placements/${id}/approve`);
export const rejectPlacement = (id, remark) =>
  axiosClient.put(`/admin/placements/${id}/reject`, { remark });