// src/services/reports.mock.service.js
// Фейковый "бэкенд" для отчётов: генерим данные один раз и фильтруем.

function randInt(min, max) {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}

function pick(arr) {
  return arr[randInt(0, arr.length - 1)];
}

function pad2(n) {
  return String(n).padStart(2, "0");
}

function toIsoLocal(dt) {
  // YYYY-MM-DDTHH:mm:ss
  return (
    dt.getFullYear() +
    "-" +
    pad2(dt.getMonth() + 1) +
    "-" +
    pad2(dt.getDate()) +
    "T" +
    pad2(dt.getHours()) +
    ":" +
    pad2(dt.getMinutes()) +
    ":" +
    pad2(dt.getSeconds())
  );
}

function parseDateTimeLocal(v) {
  // ожидаем "YYYY-MM-DDTHH:mm" (из input datetime-local) или ISO с секундами
  if (!v) return null;
  const d = new Date(v);
  if (isNaN(d.getTime())) return null;
  return d;
}

const STATUSES = ["CREATED", "PENDING", "SUCCESS", "FAILED", "CANCELED"];

const SERVICES = [
  { id: 1, name: "MegaPay" },
  { id: 2, name: "QuickMoney" },
  { id: 3, name: "FastTransfer" },
  { id: 4, name: "SecurePay" },
  { id: 5, name: "PaymentHub" },
];

const CLIENTS = [
  { id: 101, name: "Aman K." },
  { id: 102, name: "Elmirza M." },
  { id: 103, name: "Aydin A." },
  { id: 104, name: "Bakbergen B." },
  { id: 105, name: "Nazar N." },
];

function makeFakePayments(count = 250) {
  const now = new Date();
  const rows = [];

  for (let i = 0; i < count; i++) {
    const service = pick(SERVICES);
    const client = pick(CLIENTS);
    const status = pick(STATUSES);

    // случайная дата за последние 35 дней
    const created = new Date(now);
    created.setDate(created.getDate() - randInt(0, 35));
    created.setHours(randInt(0, 23), randInt(0, 59), randInt(0, 59), 0);

    let finalizedAt = null;
    if (["SUCCESS", "FAILED", "CANCELED"].includes(status)) {
      finalizedAt = new Date(created);
      finalizedAt.setMinutes(finalizedAt.getMinutes() + randInt(1, 120));
    }

    const amount = Number((randInt(100, 200000) / 100).toFixed(2)); // 1.00..2000.00

    rows.push({
      id: 100000 + i,
      clientId: client.id,
      clientName: client.name,
      serviceId: service.id,
      serviceName: service.name,
      requisite: "996" + randInt(500000000, 799999999), // условный номер
      amount,
      status,
      createdAt: toIsoLocal(created),
      finalizedAt: finalizedAt ? toIsoLocal(finalizedAt) : null,
    });
  }

  // по умолчанию newest first
  rows.sort((a, b) => (a.createdAt < b.createdAt ? 1 : -1));
  return rows;
}

// Один раз генерим и держим в памяти
const DB = {
  payments: makeFakePayments(400),
  services: SERVICES,
  statuses: STATUSES,
};

function applyFilters(rows, filters) {
  let out = rows.slice();

  const dateFrom = parseDateTimeLocal(filters?.dateFrom);
  const dateTo = parseDateTimeLocal(filters?.dateTo);
  const status = filters?.status ? String(filters.status) : "";
  const serviceId = filters?.serviceId ? Number(filters.serviceId) : null;
  const amountFrom = filters?.amountFrom !== "" && filters?.amountFrom != null ? Number(filters.amountFrom) : null;
  const amountTo = filters?.amountTo !== "" && filters?.amountTo != null ? Number(filters.amountTo) : null;

  if (dateFrom) out = out.filter((r) => new Date(r.createdAt) >= dateFrom);
  if (dateTo) out = out.filter((r) => new Date(r.createdAt) <= dateTo);

  if (status) out = out.filter((r) => r.status === status);
  if (serviceId) out = out.filter((r) => r.serviceId === serviceId);

  if (amountFrom != null && !Number.isNaN(amountFrom)) out = out.filter((r) => r.amount >= amountFrom);
  if (amountTo != null && !Number.isNaN(amountTo)) out = out.filter((r) => r.amount <= amountTo);

  return out;
}

function applySort(rows, sort) {
  // sort: "createdAt,desc" | "amount,asc" | "id,desc" | "status,asc"
  const s = sort || "createdAt,desc";
  const [field, dirRaw] = s.split(",");
  const dir = (dirRaw || "desc").toLowerCase() === "asc" ? 1 : -1;

  const get = (r) => {
    if (field === "createdAt") return r.createdAt;
    if (field === "finalizedAt") return r.finalizedAt || "";
    if (field === "amount") return r.amount;
    if (field === "id") return r.id;
    if (field === "status") return r.status;
    if (field === "serviceName") return r.serviceName;
    return r.createdAt;
  };

  return rows.slice().sort((a, b) => {
    const av = get(a);
    const bv = get(b);
    if (av < bv) return -1 * dir;
    if (av > bv) return 1 * dir;
    return 0;
  });
}

export function getMockReportMeta() {
  return {
    services: DB.services,
    statuses: DB.statuses,
  };
}

export function getMockReportPayments({ filters, page = 0, size = 20, sort = "createdAt,desc" }) {
  const filtered = applyFilters(DB.payments, filters);
  const sorted = applySort(filtered, sort);

  const totalElements = sorted.length;
  const start = page * size;
  const end = start + size;
  const content = sorted.slice(start, end);

  return Promise.resolve({
    content,
    page,
    size,
    totalElements,
  });
}

export function getMockAggregations({ filters }) {
  const filtered = applyFilters(DB.payments, filters);

  const totalCount = filtered.length;
  const totalAmount = filtered.reduce((acc, r) => acc + (Number(r.amount) || 0), 0);

  const byStatus = {};
  for (const r of filtered) byStatus[r.status] = (byStatus[r.status] || 0) + 1;

  return Promise.resolve({
    totalCount,
    totalAmount: Number(totalAmount.toFixed(2)),
    byStatus,
  });
}

// Экспорт на фронте (без бэка)
export function exportToCsv(rows) {
  const header = ["id","clientName","serviceName","requisite","amount","status","createdAt","finalizedAt"];
  const lines = [header.join(",")];

  const esc = (v) => {
    if (v === null || v === undefined) return "";
    const s = String(v);
    if (s.includes(",") || s.includes("\"") || s.includes("\n")) return `"${s.replaceAll("\"", "\"\"")}"`;
    return s;
  };

  for (const r of rows) {
    lines.push([
      esc(r.id),
      esc(r.clientName),
      esc(r.serviceName),
      esc(r.requisite),
      esc(r.amount),
      esc(r.status),
      esc(r.createdAt),
      esc(r.finalizedAt || ""),
    ].join(","));
  }

  const blob = new Blob([lines.join("\n")], { type: "text/csv;charset=utf-8" });
  downloadBlob(blob, "payments.csv");
}

export function exportToXlsxLike(rows) {
  const header = ["id","clientName","serviceName","requisite","amount","status","createdAt","finalizedAt"];

  const escapeHtml = (s) =>
    String(s ?? "").replaceAll("&", "&amp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;");

  let html = `<table><thead><tr>${header.map(h => `<th>${escapeHtml(h)}</th>`).join("")}</tr></thead><tbody>`;
  for (const r of rows) {
    html += "<tr>";
    html += `<td>${escapeHtml(r.id)}</td>`;
    html += `<td>${escapeHtml(r.clientName)}</td>`;
    html += `<td>${escapeHtml(r.serviceName)}</td>`;
    html += `<td>${escapeHtml(r.requisite)}</td>`;
    html += `<td>${escapeHtml(r.amount)}</td>`;
    html += `<td>${escapeHtml(r.status)}</td>`;
    html += `<td>${escapeHtml(r.createdAt)}</td>`;
    html += `<td>${escapeHtml(r.finalizedAt || "")}</td>`;
    html += "</tr>";
  }
  html += "</tbody></table>";

  const blob = new Blob([html], {
    type: "application/vnd.ms-excel;charset=utf-8",
  });
  downloadBlob(blob, "payments.xls");
}

function downloadBlob(blob, filename) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}
