import axiosClient from "./axiosClient";

export const getNotifications = () => axiosClient.get("/notifications");
export const markNotificationRead = (id) => axiosClient.put(`/notifications/${id}/read`);