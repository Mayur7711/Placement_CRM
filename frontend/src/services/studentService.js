import axiosClient from "./axiosClient";

export const getProfile = () => axiosClient.get("/student/profile");
export const updateProfile = (data) => axiosClient.put("/student/profile", data);

export const uploadResume = (file) => {
  const formData = new FormData();
  formData.append("file", file);
  return axiosClient.post("/student/profile/resume", formData);
};

export const registerForPlacement = () => axiosClient.post("/student/placement/register");
export const getStudentDashboard = () => axiosClient.get("/student/dashboard");