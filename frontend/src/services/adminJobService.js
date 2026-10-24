import axiosClient from "./axiosClient";

export const getAdminJobs = () => axiosClient.get("/admin/jobs");
export const getAdminJob = (id) => axiosClient.get(`/admin/jobs/${id}`);
export const createJob = (data) => axiosClient.post("/admin/jobs", data);
export const updateJob = (id, data) => axiosClient.put(`/admin/jobs/${id}`, data);
export const publishJob = (id) => axiosClient.put(`/admin/jobs/${id}/publish`);
export const closeJob = (id) => axiosClient.put(`/admin/jobs/${id}/close`);
export const deleteJob = (id) => axiosClient.delete(`/admin/jobs/${id}`);

export const getApplicants = (jobId) => axiosClient.get(`/admin/jobs/${jobId}/applicants`);
export const updateApplicationStatus = (applicationId, status) =>
  axiosClient.put(`/admin/applications/${applicationId}/status`, { status });
export const getResumeBlob = (applicationId) =>
  axiosClient.get(`/admin/applications/${applicationId}/resume`, { responseType: "blob" });