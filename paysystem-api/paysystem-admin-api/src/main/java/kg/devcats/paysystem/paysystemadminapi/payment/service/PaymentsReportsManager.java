package kg.devcats.paysystem.paysystemadminapi.payment.service;

import jakarta.servlet.http.HttpServletResponse;
import kg.devcats.paysystem.paysystemadminapi.payment.payload.PaymentReportRowDto;
import kg.devcats.paysystem.paysystemadminapi.payment.payload.PaymentStatusHistoryDto;
import kg.devcats.paysystem.paysystemadminapi.payment.payload.PaymentsAggDto;
import kg.devcats.paysystem.paysystemadminapi.payment.payload.StatusAggItemDto;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentsReportRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.SystemLogRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentsReportsManager implements PaymentsReportsService {

    private final PaymentsReportRepository reportRepository;
    private final SystemLogRepository systemLogRepository;

    @Override
    public Page<PaymentReportRowDto> list(
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            String status,
            Long serviceId,
            Long clientId,
            String requisite,
            BigDecimal amountFrom,
            BigDecimal amountTo,
            Pageable pageable
    ) {
        String normalizedRequisite = normalizeRequisite(requisite);

        return reportRepository.findPayments(
                        dateFrom,
                        dateTo,
                        status,
                        serviceId,
                        clientId,
                        normalizedRequisite,
                        amountFrom,
                        amountTo,
                        pageable
                )
                .map(v -> new PaymentReportRowDto(
                        v.getId(),
                        v.getCreatedAt(),
                        v.getClientUsername(),
                        v.getServiceName(),
                        v.getRequisite(),
                        v.getAmount(),
                        v.getStatus(),
                        v.getFinalizedAt()
                ));
    }

    @Override
    public PaymentsAggDto aggregate() {
        List<PaymentsReportRepository.StatusAggView> rows = reportRepository.aggregateByStatus();

        List<StatusAggItemDto> items = rows.stream()
                .map(r -> new StatusAggItemDto(
                        r.getStatus(),
                        r.getCount(),
                        r.getSum()
                ))
                .toList();

        long totalCount = rows.stream()
                .mapToLong(PaymentsReportRepository.StatusAggView::getCount)
                .sum();

        BigDecimal totalSum = rows.stream()
                .map(PaymentsReportRepository.StatusAggView::getSum)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new PaymentsAggDto(totalCount, totalSum, items);
    }

    @Override
    public List<PaymentStatusHistoryDto> statusHistory(Long paymentId) {
        return systemLogRepository
                .findAllByPaymentIdAndOperationOrderByRequestTimeAsc(paymentId, "PAYMENT_STATUS_CHANGED")
                .stream()
                .map(l -> new PaymentStatusHistoryDto(
                        l.getRequestTime(),
                        l.getActor(),
                        l.getMessage()
                ))
                .toList();
    }

    @Override
    public void exportCsv(
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            String status,
            Long serviceId,
            Long clientId,
            String requisite,
            BigDecimal amountFrom,
            BigDecimal amountTo,
            HttpServletResponse response
    ) throws Exception {

        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"payments.csv\"");

        try (PrintWriter w = response.getWriter()) {
            w.println("id;createdAt;clientUsername;serviceName;requisite;amount;status;finalizedAt");

            int page = 0;
            int size = 2000;

            while (true) {
                Page<PaymentReportRowDto> part = list(
                        dateFrom, dateTo, status, serviceId, clientId, requisite, amountFrom, amountTo,
                        PageRequest.of(page, size)
                );

                if (part.isEmpty()) break;

                for (PaymentReportRowDto r : part.getContent()) {
                    w.printf("%s;%s;%s;%s;%s;%s;%s;%s%n",
                            safeCsv(r.id()),
                            safeCsv(r.createdAt()),
                            safeCsv(r.clientUsername()),
                            safeCsv(r.serviceName()),
                            safeCsv(r.requisite()),
                            safeCsv(r.amount()),
                            safeCsv(r.status()),
                            safeCsv(r.finalizedAt())
                    );
                }

                w.flush();
                page++;
            }
        }
    }

    @Override
    public void exportXlsx(
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            String status,
            Long serviceId,
            Long clientId,
            String requisite,
            BigDecimal amountFrom,
            BigDecimal amountTo,
            HttpServletResponse response
    ) throws Exception {

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"payments.xlsx\"");

        try (SXSSFWorkbook wb = new SXSSFWorkbook(100)) {
            Sheet sheet = wb.createSheet("payments");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("CreatedAt");
            header.createCell(2).setCellValue("ClientUsername");
            header.createCell(3).setCellValue("ServiceName");
            header.createCell(4).setCellValue("Requisite");
            header.createCell(5).setCellValue("Amount");
            header.createCell(6).setCellValue("Status");
            header.createCell(7).setCellValue("FinalizedAt");

            int rowIdx = 1;
            int page = 0;
            int size = 2000;

            while (true) {
                Page<PaymentReportRowDto> part = list(
                        dateFrom, dateTo, status, serviceId, clientId, requisite, amountFrom, amountTo,
                        PageRequest.of(page, size)
                );

                if (part.isEmpty()) break;

                for (PaymentReportRowDto r : part.getContent()) {
                    Row row = sheet.createRow(rowIdx++);

                    row.createCell(0).setCellValue(r.id() == null ? "" : String.valueOf(r.id()));
                    row.createCell(1).setCellValue(r.createdAt() == null ? "" : r.createdAt().toString());
                    row.createCell(2).setCellValue(nullToEmpty(r.clientUsername()));
                    row.createCell(3).setCellValue(nullToEmpty(r.serviceName()));
                    row.createCell(4).setCellValue(nullToEmpty(r.requisite()));

                    if (r.amount() == null) {
                        row.createCell(5).setCellValue("");
                    } else {
                        row.createCell(5).setCellValue(r.amount().doubleValue());
                    }

                    row.createCell(6).setCellValue(nullToEmpty(r.status()));
                    row.createCell(7).setCellValue(r.finalizedAt() == null ? "" : r.finalizedAt().toString());
                }

                page++;
            }

            wb.write(response.getOutputStream());
            response.flushBuffer();
        }
    }

    private String normalizeRequisite(String requisite) {
        if (requisite == null || requisite.isBlank()) {
            return null;
        }

        String normalized = requisite.replaceAll("[^\\d]", "");

        if (normalized.isBlank()) {
            return null;
        }

        if (normalized.startsWith("996") && normalized.length() == 12) {
            return "0" + normalized.substring(3);
        }

        return normalized;
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private String safeCsv(Object v) {
        if (v == null) return "";
        String s = String.valueOf(v);
        return s.replace("\n", " ")
                .replace("\r", " ")
                .replace(";", ",");
    }
}