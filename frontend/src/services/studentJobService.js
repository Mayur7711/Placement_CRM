import axiosClient from "./axiosClient";

export const searchJobs = (params) => axiosClient.get("/student/jobs", { params });
export const getJob = (id) => axiosClient.get(`/student/jobs/${id}`);
export const applyToJob = (id, coverNote) =>
  axiosClient.post(`/student/jobs/${id}/apply`, { coverNote });
export const getMyApplications = () => axiosClient.get("/student/applications");