package com.tres_m.repositories;

import com.tres_m.entity.Complex;
import com.tres_m.entity.ComplexBlock;
import com.tres_m.entity.Property;
import com.tres_m.entity.PropertyLandlord;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;

import java.awt.image.BufferedImageOp;
import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyRepository extends JpaRepository<Property, String> {

    Optional<Property> findByUuid(String uuid);

    Page<Property> findByComplex(Complex complex, Pageable pageable);

    @Query("SELECT MAX(p.propertyId) FROM Property p WHERE p.complex = :complex")
    Optional<Integer> findMaxLocalIdByComplex(Complex complex);

    @Query("SELECT MAX(p.propertyId) FROM Property p WHERE p.block = :complexBlock")
    Optional<Integer> findMaxLocalIdByComplexBlock(ComplexBlock complexBlock);

//    Optional<Property> findByPropertyIdAndComplex(Integer propertyId, ComplexBlock complex);

    long countByBlock(ComplexBlock complexBlock);

    // ---- CORRETO: precisa de Pageable ----
    Page<Property> findByBlock(ComplexBlock complexBlock, Pageable pageable);



}
