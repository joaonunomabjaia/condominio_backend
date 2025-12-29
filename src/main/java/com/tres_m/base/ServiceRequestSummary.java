package com.tres_m.base;

import java.time.LocalDateTime;

public interface ServiceRequestSummary {
    Long serviceId();
    String serviceName();
    String serviceLifeCycleStatus();
    Long totalRequests();
    Long completedRequests();
    Long pendingRequests();
    Long rejectedRequests();
    LocalDateTime latestRequestDate();
    Long latestRequesterId();
    String latestRequesterName();
    String latestRequestMessage();
}
