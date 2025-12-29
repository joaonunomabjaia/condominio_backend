package com.tres_m.base;

import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;

@Getter
@Setter
@Serdeable // Permite a serialização e desserialização no Micronaut
public class ServiceRequestSummaryDTO {

    private Long serviceId;
    private String serviceTitle;
    private String serviceLifeCycleStatus;

    private long totalRequests;
    private long completedRequests;
    private long pendingRequests;
    private long rejectedRequests;
    private Date createdAt; // Aqui a data de criação do serviço (se existir)


    public ServiceRequestSummaryDTO(
            Long serviceId,
            String serviceTitle,
            String serviceLifeCycleStatus,
            long totalRequests,
            long completedRequests,
            long pendingRequests,
            long rejectedRequests,
            Date createdAt
    ) {
        this.serviceId = serviceId;
        this.serviceTitle = serviceTitle;
        this.serviceLifeCycleStatus = serviceLifeCycleStatus;
        this.totalRequests = totalRequests;
        this.completedRequests = completedRequests;
        this.pendingRequests = pendingRequests;
        this.rejectedRequests = rejectedRequests;
        this.createdAt = createdAt;
    }

    // Getters e Setters
}