package com.spacemining.domain.entity;

import com.spacemining.domain.valueobject.ReportStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * DOMAIN ENTITY – Report
 * Consolidação de dados de uma missão enviada à Terra.
 */
public class Report {

    private final String reportId;
    private final String missionId;
    private final LocalDateTime generatedAt;
    private LocalDateTime sentAt;
    private BigDecimal totalExtractedKg;
    private int totalExtractions;
    private int totalAlerts;
    private ReportStatus status;
    private String contentSummary;

    public Report(String missionId, BigDecimal totalExtractedKg,
                  int totalExtractions, int totalAlerts, String contentSummary) {
        this.reportId = UUID.randomUUID().toString();
        this.generatedAt = LocalDateTime.now();
        this.status = ReportStatus.GENERATED;
        this.missionId = Objects.requireNonNull(missionId);
        this.totalExtractedKg = totalExtractedKg != null ? totalExtractedKg : BigDecimal.ZERO;
        this.totalExtractions = Math.max(0, totalExtractions);
        this.totalAlerts = Math.max(0, totalAlerts);
        this.contentSummary = Objects.requireNonNull(contentSummary, "Content summary is required");
    }

    // Reconstruction
    public Report(String reportId, String missionId, LocalDateTime generatedAt, LocalDateTime sentAt,
                  BigDecimal totalExtractedKg, int totalExtractions, int totalAlerts,
                  ReportStatus status, String contentSummary) {
        this.reportId = reportId;
        this.missionId = missionId;
        this.generatedAt = generatedAt;
        this.sentAt = sentAt;
        this.totalExtractedKg = totalExtractedKg;
        this.totalExtractions = totalExtractions;
        this.totalAlerts = totalAlerts;
        this.status = status;
        this.contentSummary = contentSummary;
    }

    public void markAsSent() {
        if (this.status != ReportStatus.GENERATED)
            throw new IllegalStateException("Only GENERATED reports can be sent");
        this.status = ReportStatus.SENT;
        this.sentAt = LocalDateTime.now();
    }

    public void acknowledge() {
        if (this.status != ReportStatus.SENT)
            throw new IllegalStateException("Only SENT reports can be acknowledged");
        this.status = ReportStatus.ACKNOWLEDGED;
    }

    public String getReportId() { return reportId; }
    public String getMissionId() { return missionId; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public LocalDateTime getSentAt() { return sentAt; }
    public BigDecimal getTotalExtractedKg() { return totalExtractedKg; }
    public int getTotalExtractions() { return totalExtractions; }
    public int getTotalAlerts() { return totalAlerts; }
    public ReportStatus getStatus() { return status; }
    public String getContentSummary() { return contentSummary; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Report that)) return false;
        return reportId.equals(that.reportId);
    }
    @Override public int hashCode() { return Objects.hash(reportId); }
}
