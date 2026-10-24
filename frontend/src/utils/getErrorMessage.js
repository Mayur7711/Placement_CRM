export function getErrorMessage(error) {
  if (!error.response) {
    return "Cannot reach the server. Check that the backend is running and CORS is allowed.";
  }
  return error.response.data?.message || "Something went wrong (status " + error.response.status + ").";
}