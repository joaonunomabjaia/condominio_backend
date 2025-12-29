package com.tres_m.base;

import com.tres_m.entity.User;
import com.tres_m.util.DateUtils;
import com.tres_m.util.LifeCycleStatus;

public abstract class BaseService {
    protected void addCreationAuditInfo(BaseEntity entity, User user) {
        entity.setCreatedBy(user.getUuid());
        entity.setCreatedAt(DateUtils.getCurrentDate());
    }

    protected void addUpdateAuditInfo(BaseEntity newEntity, BaseEntity oldEntity, User user) {
        newEntity.setCreatedBy(oldEntity.getCreatedBy());
        newEntity.setCreatedAt(oldEntity.getCreatedAt());
        newEntity.setUpdatedBy(user.getUuid());
        newEntity.setUpdatedAt(DateUtils.getCurrentDate());
    }
}
