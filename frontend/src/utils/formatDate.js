export const formatDate = (value) =>
  value ? new Date(value).toLocaleDateString("en-IN") : "-";

export const formatDateTime = (value) =>
  value ? new Date(value).toLocaleString("en-IN") : "-";