import axios from "axios";

export async function getDashboardMetrics({ period, dateFrom, dateTo } = {}) {

  const token = localStorage.getItem("accessToken");

  const params = {};
  if (period) params.period = period;
  if (dateFrom) params.dateFrom = dateFrom;
  if (dateTo) params.dateTo = dateTo;

  const { data } = await axios.get("/api/dashboard/metrics", {
    params,
    headers: {
      Authorization: `Bearer ${token}`
    }
  });

  return data;
}