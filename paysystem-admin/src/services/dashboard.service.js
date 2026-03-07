import axios from "axios";

export async function getDashboardMetrics(period = "7d") {

  const token = localStorage.getItem("accessToken");

  const { data } = await axios.get("/api/dashboard/metrics", {
    params: { period },
    headers: {
      Authorization: `Bearer ${token}`
    }
  });

  return data;
}