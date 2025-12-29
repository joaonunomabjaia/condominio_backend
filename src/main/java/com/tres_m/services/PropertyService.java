package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.dto.ComplexBlockRegisterRequestDTO;
import com.tres_m.dto.PropertyRegisterDTO;
import com.tres_m.entity.*;
import com.tres_m.enums.BlockType;
import com.tres_m.enums.PropertyType;
import com.tres_m.repositories.ComplexBlockRepository;
import com.tres_m.repositories.PropertyLandlordRepository;
import com.tres_m.repositories.PropertyRepository;
import com.tres_m.repositories.TenantRepository;
import com.tres_m.util.DateUtils;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.http.HttpStatus;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Singleton
public class PropertyService extends BaseService {

    @Inject
    ComplexBlockRepository complexBlockRepository;

    private final PropertyRepository propertyRepository;
    private final ComplexService complexService;
    @Inject
    PropertyLandlordRepository propertyLandlordRepository;
    @Inject
    TenantRepository tenantRepository;

    public PropertyService(PropertyRepository propertyRepository, ComplexService complexService) {
        this.propertyRepository = propertyRepository;
        this.complexService = complexService;
    }

    public Page<Property> findAllByComplex(Complex complex, Pageable pageable) {
        return propertyRepository.findByComplex(complex, pageable);
    }

    public Optional<Property> findByUuid(String uuid) {
        return propertyRepository.findByUuid(uuid);
    }

    @Transactional
    public Property create(PropertyRegisterDTO propertyDTO, Complex complex, ComplexBlock complexBlock, User user) {
        // 🔎 1. Verifica duplicidade de código
//        propertyRepository.findByLocalId(propertyDTO.getLocalI, complex)
//                .ifPresent(p -> {
//                    throw new HttpStatusException(HttpStatus.CONFLICT, "Código da unidade já existe neste condomínio");
//                });

        // 🔢 2. Gera o próximo localId (número sequencial dentro do condomínio)
        Integer nextLocalId = propertyRepository.findMaxLocalIdByComplex(complex).orElse(0) + 1;

        // 🏗️ 3. Cria nova propriedade
        Property property = new Property();
        property.setComplex(complex);
        property.setPropertyId(nextLocalId);
        property.setPropertyShortName(propertyDTO.getPropertyShortName());
        property.setPropertyName(propertyDTO.getPropertyName());
        property.setAccountableBalance(propertyDTO.getAccountableBalance());
        property.setAvailableBalance(propertyDTO.getAvailableBalance());
        property.setPropertyType(PropertyType.valueOf(propertyDTO.getPropertyType()));
        property.setBlock(complexBlock);
        property.setPropertyName("NÃO CADASTRADO");
        property.setCreatedAt(DateUtils.getCurrentDate());
        property.setCreatedBy(user.getUuid());

        Property saved = propertyRepository.save(property);
        complexBlock.setQuantUnits(complexBlock.getQuantUnits()+1);
        complexBlock.setUpdatedAt(DateUtils.getCurrentDate());
        complexBlock.setUpdatedBy(user.getUuid());

        complexBlockRepository.update(complexBlock);

        return saved;
    }

    @Transactional
    public void createPropertiesOfBlock(ComplexBlockRegisterRequestDTO dto, Complex complex, ComplexBlock complexBlock, User user) {

        long totalProperties = propertyRepository.countByBlock(complexBlock);

        for (int i = 0; i < dto.getQuantUnits(); i++) {

            Property property = new Property();
            if (BlockType.valueOf(dto.getBlockType()).equals(BlockType.HORIZONTAL)) {
                property.setPropertyShortName("CASA_" + String.format("%03d", totalProperties + i + 1));
                property.setPropertyType(PropertyType.CASA);
            } else {
                property.setPropertyShortName("FLAT_" + String.format("%03d", totalProperties + i + 1));
                property.setPropertyType(PropertyType.FLAT);
            }

            Integer nextLocalId = propertyRepository.findMaxLocalIdByComplex(complex).orElse(0) + 1;

            property.setComplex(complex);
            property.setPropertyId(nextLocalId);
            property.setAccountableBalance(BigDecimal.ZERO);
            property.setAvailableBalance(BigDecimal.ZERO);
            property.setBlock(complexBlock);
            property.setPropertyName("NÃO CADASTRADO");
            property.setCreatedAt(DateUtils.getCurrentDate());
            property.setCreatedBy(user.getUuid());

            propertyRepository.save(property);

            complexBlock.setQuantUnits(complexBlock.getQuantUnits() + 1);
            complexBlock.setUpdatedAt(DateUtils.getCurrentDate());
            complexBlock.setUpdatedBy(user.getUuid());

            complexBlockRepository.update(complexBlock);

        }
    }

    @Transactional
    public void changePropertyOwner(Property property, User newOwner, User loggedUser) {

        // 1️⃣ Verificar se o user É landlord desta property
        PropertyLandlord newOwnerPL = propertyLandlordRepository
                .findByUserUuidAndPropertyUuid(newOwner.getUuid(), property.getUuid())
                .orElseThrow(() -> new HttpStatusException(
                        HttpStatus.BAD_REQUEST,
                        "O utilizador selecionado não é proprietário desta unidade."
                ));

        // 2️⃣ Buscar todos os landlords da unidade
        java.util.List<PropertyLandlord> landlords = propertyLandlordRepository.findByProperty(property);

        if (landlords.isEmpty()) {
            throw new HttpStatusException(HttpStatus.CONFLICT,
                    "A unidade não possui proprietários registados.");
        }

        // 3️⃣ Atualizar flags (apenas 1 responsável)
        for (PropertyLandlord pl : landlords) {
            boolean isResponsible = pl.getUser().getUuid().equals(newOwner.getUuid());
            pl.setIsResponsible(isResponsible);
            pl.setUpdatedAt(DateUtils.getCurrentDate());
            pl.setUpdatedBy(loggedUser.getUuid());
            propertyLandlordRepository.update(pl);
        }

        // 4️⃣ Atualizar Property
        property.setOwnerUuid(newOwner.getUuid());
        property.setHasOwner(true);
        property.setPropertyName(newOwner.getFirstName()+ ' ' +newOwner.getLastName());
        property.setUpdatedAt(DateUtils.getCurrentDate());
        property.setUpdatedBy(loggedUser.getUuid());
        propertyRepository.update(property);
    }

    @Transactional
    public void changePropertyTenant(Property property, Tenant newTenant, User loggedUser) {

        // 1️⃣ Validar se o tenant realmente pertence à property
        if (!newTenant.getProperty().getUuid().equals(property.getUuid())) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST,
                    "O tenant selecionado não pertence a esta propriedade.");
        }

        // 2️⃣ Buscar todos os tenants da property
        List<Tenant> tenants = tenantRepository.findByProperty(property);

        if (tenants.isEmpty()) {
            throw new HttpStatusException(HttpStatus.CONFLICT,
                    "A unidade não possui tenants registados.");
        }

        // 3️⃣ Atualizar flags do responsável
        for (Tenant t : tenants) {
            boolean isResponsible = t.getUuid().equals(newTenant.getUuid());
            t.setIsResponsible(isResponsible);
            t.setUpdatedAt(DateUtils.getCurrentDate());
            t.setUpdatedBy(loggedUser.getUuid());
            tenantRepository.update(t);
        }

        // 4️⃣ Atualizar Property
        property.setTenantUuid(newTenant.getUuid());
        property.setTenantName(newTenant.getPerson().getFirstName()+ ' ' +newTenant.getPerson().getLastName());
        property.setHasTenant(true);
        property.setUpdatedAt(DateUtils.getCurrentDate());
        property.setUpdatedBy(loggedUser.getUuid());
        propertyRepository.update(property);
    }


    @Transactional
    public void delete(String uuid) {
        Property property = propertyRepository.findByUuid(uuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Propriedade não encontrada"));
        propertyRepository.delete(property);
    }

    public Page<Property> findAllByComplexBlock(ComplexBlock complexBlock, @Nullable Pageable pageable) {
        return propertyRepository.findByBlock(complexBlock, pageable);
    }
}
