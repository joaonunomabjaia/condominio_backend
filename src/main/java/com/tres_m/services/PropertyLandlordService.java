package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.dto.PropertyLandlordDTO;
import com.tres_m.entity.Property;
import com.tres_m.entity.PropertyLandlord;
import com.tres_m.entity.User;
import com.tres_m.repositories.PropertyLandlordRepository;
import com.tres_m.repositories.PropertyRepository;
import com.tres_m.util.DateUtils;
import com.tres_m.util.LifeCycleStatus;
import com.tres_m.util.Utilities;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.persistence.Id;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@Singleton
public class PropertyLandlordService extends BaseService {

    @Inject
    PropertyRepository propertyRepository;

    private final PropertyLandlordRepository repository;

    private static final Logger LOG = LoggerFactory.getLogger(ComplexCodeService.class);

    public PropertyLandlordService(PropertyLandlordRepository repository) {
        this.repository = repository;
    }

    public Page<PropertyLandlord> findAllByProperty(Property property, Pageable pageable) {
        return repository.findByProperty(property, pageable);
    }

    public Optional<PropertyLandlord> findByUuid(String uuid) {
        return repository.findByUuid(uuid);
    }

    @Transactional
    public PropertyLandlord create(PropertyLandlord landlord, Property property, User user) {
        landlord.setProperty(property);
        landlord.setUser(user);
        landlord.setStartDate(DateUtils.getCurrentDate());
        landlord.setCreatedAt(DateUtils.getCurrentDate());
        landlord.setCreatedBy(user.getUuid());

        PropertyLandlord savedLandLoard = repository.save(landlord);

        //Actualizar Property
        property.setHasOwner(true);
        if (!property.getHasOwner()) {
            property.setOwnerUuid(user.getUuid());
            property.setPropertyName(user.getFirstName() + " " + user.getLastName());
        }
        property.setUpdatedAt(DateUtils.getCurrentDate());
        property.setUpdatedBy(user.getUuid());

        propertyRepository.update(property);

        return savedLandLoard;
    }

    public Page<PropertyLandlord> findLandlordsByUserAndComplex(
            String userUuid,
            String complexUuid,
            Pageable pageable
    ) {
        try {
            LOG.info("🔎 Buscando landlords para user={} no complex={} page={}", userUuid, complexUuid, pageable);

            Page<PropertyLandlord> result =
                    repository.findByUserAndComplex(userUuid, complexUuid, pageable);

            if (result.getContent().isEmpty()) {
                LOG.warn("⚠ Nenhum landlord encontrado para user={} no complex={}", userUuid, complexUuid);
            } else {
                LOG.info("✅ Encontrados {} landlords (total)", result.getTotalSize());
            }

            return result;

        } catch (Exception e) {
            LOG.error("❌ Erro ao buscar landlords user={} complex={}: {}", userUuid, complexUuid, e.getMessage(), e);
            throw new HttpStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Erro ao buscar proprietários do condomínio."
            );
        }
    }



    @Transactional
    public PropertyLandlord update(PropertyLandlordDTO dto, User user) {
        PropertyLandlord landlord = repository.findByUuid(dto.getUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Proprietário não encontrado"));

        landlord.setIsResident(dto.getIsResident());
        landlord.setOwnershipPercentage(dto.getOwnershipPercentage());
        landlord.setUpdatedAt(DateUtils.getCurrentDate());
        landlord.setUpdatedBy(user.getUuid());

        return repository.update(landlord);
    }

    @Transactional
    public void delete(String uuid) {
        PropertyLandlord landlord = repository.findByUuid(uuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Proprietário não encontrado"));
        repository.delete(landlord);
    }
}
