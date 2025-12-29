package com.tres_m.entity;

import com.tres_m.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "property_workers")
@Getter
@Setter
public class PropertyWorker extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_uuid")
    private Property property; // Unidade para qual trabalha

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_uuid")
    private User user; // opcional (situacao em que ele podera usar o app)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "person_uuid")
    private Person person; // opcional Se nao for user do sistema

    @Column(name = "worker_sequence_number")
    private Integer workerSequenceNumber;

    @Column(name = "worker_id_book")
    private String workerIdBook;


    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "worker_start_date")
    private Date workerStartDate;


    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "worker_end_date")
    private Date workerEndDate;

    @Column(name = "worker_access_card")
    private String workerAccessCard;

    @Column(name = "is_worker_access_card_active")
    private Boolean isWorkerAccessCardActive;

    @Column(name = "aditional_info")
    private String aditionalInfo;
}
