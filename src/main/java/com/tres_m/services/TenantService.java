package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.dto.TenantDTO;
import com.tres_m.entity.*;
import com.tres_m.repositories.PropertyRepository;
import com.tres_m.repositories.TenantRepository;
import com.tres_m.util.DateUtils;
import com.tres_m.util.LifeCycleStatus;
import com.tres_m.util.Utilities;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

@Singleton
public class TenantService extends BaseService {

    private final TenantRepository repository;

    @Inject
    PropertyRepository propertyRepository;


    private static final Logger LOG = LoggerFactory.getLogger(ComplexCodeService.class);

    public TenantService(TenantRepository repository) {
        this.repository = repository;
    }

    public Page<Tenant> findAllByProperty(Property property, Pageable pageable) {
        return repository.findByProperty(property, pageable);
    }

    public Optional<Tenant> findByUuid(String uuid) {
        return repository.findByUuid(uuid);
    }

    @Transactional
    public Tenant create(Tenant tenant, Property property, Person person, PropertyLandlord landlord, Tenant responsable, User user) {
        tenant.setProperty(property);
        tenant.setPerson(person);
        tenant.setLandlord(landlord);
        tenant.setTenantResponsable(responsable);
        tenant.setCreatedAt(DateUtils.getCurrentDate());
        tenant.setCreatedBy(user.getUuid());

        Tenant savedTenant = repository.save(tenant);
        //Actualizar Property
        if(!property.getHasTenant()){ // Se ainda nao tiver Tenant
            property.setHasTenant(true);
            property.setTenantUuid(savedTenant.getUuid());
            property.setUpdatedAt(DateUtils.getCurrentDate());
            property.setUpdatedBy(user.getUuid());

            propertyRepository.update(property);
        }
        return savedTenant;
    }

    public Page<Tenant> findTenantsByPersonAndComplex(
            String personUuid,
            String complexUuid,
            Pageable pageable
    ) {
        try {
            LOG.info("🔎 Buscando tenants para person={} no complex={} page={}",
                    personUuid, complexUuid, pageable);

            Page<Tenant> result =
                    repository.findByPersonAndComplex(complexUuid, personUuid, pageable);

            if (result.getContent().isEmpty()) {
                LOG.warn("⚠ Nenhum tenant encontrado para person={} no complex={}",
                        personUuid, complexUuid);
            } else {
                LOG.info("✅ Encontrados {} tenants (total)", result.getTotalSize());
            }

            return result;

        } catch (Exception e) {
            LOG.error("❌ Erro ao buscar tenants person={} complex={}: {}",
                    personUuid, complexUuid, e.getMessage(), e);

            throw new HttpStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Erro ao buscar moradores do condomínio."
            );
        }
    }


    @Transactional
    public Tenant update(TenantDTO dto, User user) {
        Tenant tenant = repository.findByUuid(dto.getUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Morador não encontrado"));

        tenant.setIsResponsible(dto.getIsResponsible());
        tenant.setStartDate(dto.getStartDate());
        tenant.setEndDate(dto.getEndDate());
        tenant.setUpdatedAt(DateUtils.getCurrentDate());
        tenant.setUpdatedBy(user.getUuid());

        return repository.update(tenant);
    }

    @Transactional
    public void delete(String uuid) {
        Tenant tenant = repository.findByUuid(uuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Morador não encontrado"));
        repository.delete(tenant);
    }
}
