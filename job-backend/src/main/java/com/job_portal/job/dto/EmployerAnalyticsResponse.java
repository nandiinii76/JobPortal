package com.job_portal.job.dto;

public class EmployerAnalyticsResponse {

    private Long totalApplications;
    private Long applied;
    private Long shortlisted;
    private Long interview;
    private Long rejected;
    private Long hired;

    public EmployerAnalyticsResponse() {
    }

    public static Builder builder() {
        return new Builder();
    }

    public Long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(Long value) { this.totalApplications = value; }
    public Long getApplied() { return applied; }
    public void setApplied(Long value) { this.applied = value; }
    public Long getShortlisted() { return shortlisted; }
    public void setShortlisted(Long value) { this.shortlisted = value; }
    public Long getInterview() { return interview; }
    public void setInterview(Long value) { this.interview = value; }
    public Long getRejected() { return rejected; }
    public void setRejected(Long value) { this.rejected = value; }
    public Long getHired() { return hired; }
    public void setHired(Long value) { this.hired = value; }

    public static class Builder {
        private final EmployerAnalyticsResponse response = new EmployerAnalyticsResponse();
        public Builder totalApplications(Long value) { response.totalApplications = value; return this; }
        public Builder applied(Long value) { response.applied = value; return this; }
        public Builder shortlisted(Long value) { response.shortlisted = value; return this; }
        public Builder interview(Long value) { response.interview = value; return this; }
        public Builder rejected(Long value) { response.rejected = value; return this; }
        public Builder hired(Long value) { response.hired = value; return this; }
        public EmployerAnalyticsResponse build() { return response; }
    }
}
