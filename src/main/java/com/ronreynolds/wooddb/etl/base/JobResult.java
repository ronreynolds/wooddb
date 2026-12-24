package com.ronreynolds.wooddb.etl.base;

import com.ronreynolds.util.jackson.ObjectMappers;

import java.util.Map;

public record JobResult(int jobId, boolean success, Map<String, Object> details) {
    public String toJson() {
        return ObjectMappers.toCompactJson(this);
    }

    public static JobResult success(JobDescriptor job, Map<String,Object> details) {
        return new JobResult(job.getJobId(), true, details);
    }
    public static JobResult failure(JobDescriptor job, Map<String,Object> details) {
        return new JobResult(job.getJobId(), false, details);
    }
}