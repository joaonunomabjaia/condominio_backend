package com.tres_m.dto;

import com.tres_m.base.BaseEntityDTO;
import com.tres_m.entity.TenantWorker;
import io.micronaut.core.annotation.Creator;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Serdeable
public class WorkerDTO extends BaseEntityDTO {

    private ComplexDTO complex;
    private PropertyDTO property;
    private UserDTO user;
    private Integer workerSequenceNumber;
    private String workerIdBook;
    private Date workerStartDate;
    private Date workerEndDate;
    private String workerAccessCard;
    private Boolean isWorkerAccessCardActive;
    private String aditionalInfo;

    @Creator
    public WorkerDTO() {
    }

    public WorkerDTO(TenantWorker tenantWorker) {
        super(tenantWorker);
        this.workerSequenceNumber = tenantWorker.getWorkerSequenceNumber();
        this.workerIdBook = tenantWorker.getWorkerIdBook();
        this.workerStartDate = tenantWorker.getWorkerStartDate();
        this.workerEndDate = tenantWorker.getWorkerEndDate();
        this.workerAccessCard = tenantWorker.getWorkerAccessCard();
        this.isWorkerAccessCardActive = tenantWorker.getIsWorkerAccessCardActive();
        this.aditionalInfo = tenantWorker.getAditionalInfo();

//        if (tenantWorker.getComplex() != null) {
//            this.complex = new ComplexDTO(tenantWorker.getComplex());
//        }
//
//        if (tenantWorker.getProperty() != null) {
//            this.property = new PropertyDTO(tenantWorker.getProperty());
//        }
//
//        if (tenantWorker.getUser() != null) {
//            this.user = new UserDTO(tenantWorker.getUser());
//        }
    }

    public TenantWorker toEntity() {
        TenantWorker tenantWorker = new TenantWorker();
        tenantWorker.setUuid(this.getUuid());
        tenantWorker.setWorkerSequenceNumber(this.workerSequenceNumber);
        tenantWorker.setWorkerIdBook(this.workerIdBook);
        tenantWorker.setWorkerStartDate(this.workerStartDate);
        tenantWorker.setWorkerEndDate(this.workerEndDate);
        tenantWorker.setWorkerAccessCard(this.workerAccessCard);
        tenantWorker.setIsWorkerAccessCardActive(this.isWorkerAccessCardActive);
        tenantWorker.setAditionalInfo(this.aditionalInfo);

//        if (this.complex != null) {
//            tenantWorker.setComplex(this.complex.toEntity());
//        }
//
//        if (this.property != null) {
//            tenantWorker.setProperty(this.property.toEntity());
//        }

        if (this.user != null) {
//            worker.setUser(this.user.toEntity());
        }

        return tenantWorker;
    }
}
