package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.dto.RegisterComplexRequestDTO;
import com.tres_m.entity.*;
import com.tres_m.enums.*;
import com.tres_m.repositories.*;
import com.tres_m.util.DateUtils;
import com.tres_m.util.EmailSender;
import com.tres_m.util.LifeCycleStatus;
import com.tres_m.util.Utilities;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Singleton
public class ComplexService extends BaseService {

    private static final Logger LOG = LoggerFactory.getLogger(ComplexCodeService.class);

    private final ComplexRepository complexRepository;

    private final UserRepository userRepository;

    private final UserComplexRepository userComplexRepository;

    @Inject
    DistrictService districtService;

    @Inject
    UserService userService;

    @Inject
    RoleRepository roleRepository;

    @Inject
    UserRoleService userRoleService;

    @Inject
    private EmailSender emailSender;

    @Inject
    private ComplexBlockService complexBlockService;

    @Inject
    private PropertyRepository propertyRepository;

    public ComplexService(ComplexRepository complexRepository, UserRepository userRepository, UserComplexRepository userComplexRepository) {
        this.complexRepository = complexRepository;
        this.userRepository = userRepository;
        this.userComplexRepository = userComplexRepository;
    }
    public Page<Complex> findAll(@Nullable Pageable pageable) {
        return complexRepository.findAll(pageable);
    }

    public Page<Complex> searchByUsername(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));
        var userComplexes = userComplexRepository.findByUserUuid(user.getUuid());
        var complexUuids = userComplexes.stream()
                .map(uc -> uc.getComplex().getUuid()) // ✅ pegar ID do Complex, não do UserComplex
                .toList();
        return complexRepository.findActiveByUuidIn(complexUuids, pageable);
    }




    public Optional<Complex> findByUuid(String uuid) {
        return complexRepository.findByUuid(uuid);
    }


    @Transactional
    public Complex create(Complex complex, User user) {
        complex.setUuid(Utilities.generateUUID());
        complex.setCreatedAt(DateUtils.getCurrentDate());
        complex.setCreatedBy(user.getUuid());

        // Primeiro salva o Complex
        Complex savedComplex = complexRepository.save(complex);

        // Cria a associação UserComplex
        UserComplex userComplex = new UserComplex();
        userComplex.setUser(user);
        userComplex.setComplex(savedComplex);
        userComplex.setUuid(Utilities.generateUUID());
        userComplex.setCreatedAt(DateUtils.getCurrentDate());
        userComplex.setCreatedBy(user.getUuid());

        userComplexRepository.save(userComplex);

        return savedComplex;
    }

    @Transactional
    public Complex update(Complex complex, User user) {
        Complex toUpdate = complexRepository.findByUuid(complex.getUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Condominio a ser actualizado não foi encontrado"));

        toUpdate.setComplexName(complex.getComplexName());
        toUpdate.setComplexShortName(complex.getComplexShortName());
        toUpdate.setLicenseStartDate(complex.getLicenseStartDate());
        toUpdate.setLicenseEndDate(complex.getLicenseEndDate());
        toUpdate.setLicenseKey(complex.getLicenseKey());
        toUpdate.setAdministrativeMinimumQuorum(complex.getAdministrativeMinimumQuorum());
        toUpdate.setNumberOfProperties(complex.getNumberOfProperties());
        toUpdate.setAccessDeviceMonthsAfterPayment(complex.getAccessDeviceMonthsAfterPayment());
        toUpdate.setVehiclesLimit(complex.getVehiclesLimit());
        toUpdate.setAccessDevicesLimit(complex.getAccessDevicesLimit());
        toUpdate.setComplexVat(complex.getComplexVat());
        toUpdate.setDistrict(complex.getDistrict());
        toUpdate.setBairroOuLocalidade(complex.getBairroOuLocalidade());
        toUpdate.setLatitude(complex.getLatitude());
        toUpdate.setLongitude(complex.getLongitude());
        toUpdate.setUpdatedAt(DateUtils.getCurrentDate());
        toUpdate.setUpdatedBy(user.getUuid());

        return complexRepository.update(toUpdate);
    }

    @Transactional
    public void delete(String uuid) {
        Optional<Complex> existing = complexRepository.findByUuid(uuid);
        if (existing.isEmpty()) {
            throw new RuntimeException("Complex not found with UUID: " + uuid);
        }

        Complex complex = existing.get();

        complexRepository.delete(complex);
    }

    @Transactional
    public Complex updateLifeCycleStatus(String uuid, LifeCycleStatus newStatus) {
        Optional<Complex> existing = complexRepository.findByUuid(uuid);
        if (existing.isEmpty()) {
            throw new RuntimeException("Complex not found with UUID: " + uuid);
        }

        Complex complex = existing.get();
        complex.setUpdatedAt(DateUtils.getCurrentDate());
        return complexRepository.update(complex);
    }

    @Transactional
    public Complex registerComplex(RegisterComplexRequestDTO dto) {

        final Date now = DateUtils.getCurrentDate();
        final Date licenseEnd = DateUtils.addYearsDate(now, 1);

        // -------------------------------
        // 1. Validar e buscar distrito
        // -------------------------------
        District district = districtService.findByUuid(dto.getDistrictUuid())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Distrito não encontrado: " + dto.getDistrictUuid()));


        // -------------------------------
        // 2. Criar usuário administrador
        // -------------------------------
        if (dto.getPassword() != null &&
                !dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new HttpStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "As passwords não conferem");
        }

        User admin = new User();
        admin.setDistrict(district);
        admin.setFirstName(dto.getFirstName());
        admin.setLastName(dto.getLastName());
        admin.setEmail(dto.getEmail());
        admin.setStatus(UserStatus.PENDING_OTP_VERIFICATION.name());
        admin.setSex(dto.getSex());
        admin.setBirthdate(dto.getBirthdate());
        admin.setAlternativePhone(dto.getAltPhone());

        // username = email ou telefone
        admin.setUsername(dto.isUsePhoneAsUsername() ? dto.getPhone() : dto.getEmail());
        admin.setPassword(dto.getPassword());

        // OTP
        String otp = Utilities.generateNumericOTP(6);
        admin.setOtpCode(otp);
        admin.setOtpExpiry(DateUtils.addMinutesDate(now, 10));

        User savedAdmin = userService.create(admin);


        // -------------------------------
        // 2.1 Associar role ADMIN
        // -------------------------------
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new IllegalArgumentException("Role ADMIN não encontrada"));

        UserRole userRole = new UserRole();
        userRole.setUser(savedAdmin);
        userRole.setRole(adminRole);
        userRoleService.create(userRole);


        // -------------------------------
        // 3. Criar complexo
        // -------------------------------
        Complex complex = new Complex();
        complex.setDistrict(district);
        complex.setComplexName(dto.getComplexName());
        complex.setComplexShortName(dto.getComplexShortName());
        complex.setStatus(ComplexStatus.ACTIVE);
        complex.setComplexAddress(dto.getComplexAddress());
        complex.setBairroOuLocalidade(dto.getBairroOuLocalidade());
        complex.setLicenseStartDate(now);
        complex.setLicenseEndDate(licenseEnd);
        complex.setQuantBlocks(dto.getBlocks().size());
        complex.setComplexAdministratorUuid(savedAdmin.getUuid());
        complex.setComplexAdministratorName(savedAdmin.getFirstName() + " " + savedAdmin.getLastName());
        complex.setCreatedAt(now);
        complex.setCreatedBy(savedAdmin.getUuid());
        complex.setNuit(dto.getNuit());

        Complex savedComplex = complexRepository.save(complex);


        // -------------------------------
        // 4. Ligação UserComplex
        // -------------------------------
        UserComplex userComplex = new UserComplex();
        userComplex.setUser(savedAdmin);
        userComplex.setComplex(savedComplex);
        userComplex.setUserType(UserTypeOnComplex.COMPLEX_ADMIN.name());
        userComplex.setComplexAdministrator(true);
        userComplex.setCreatedAt(now);
        userComplex.setCreatedBy(savedAdmin.getUuid());
        userComplexRepository.save(userComplex);


        // -------------------------------
        // 5. Criar blocos
        // -------------------------------
        List<ComplexBlock> savedBlocks = new ArrayList<>();

        for (RegisterComplexRequestDTO.BlockDTO blockDTO : dto.getBlocks()) {

            BlockType blockType = BlockType.valueOf(blockDTO.getBlockType());

            ComplexBlock block = new ComplexBlock();
            block.setBlockName(blockDTO.getBlockName());
            block.setBlockType(blockType);
            block.setQuantUnits(blockDTO.getQuantUnits());
            block.setComplex(savedComplex);

            savedBlocks.add(complexBlockService.create(block, savedComplex, savedAdmin));
        }


        // -------------------------------
        // 6. Criar unidades (melhorado)
        // -------------------------------
        List<Property> allProperties = new ArrayList<>();

        int localCounter = propertyRepository.findMaxLocalIdByComplex(complex).orElse(0);

        for (ComplexBlock block : savedBlocks) {

            for (int i = 0; i < block.getQuantUnits(); i++) {
                localCounter++;

                Property p = new Property();
                boolean isHorizontal = block.getBlockType() == BlockType.HORIZONTAL;

                p.setPropertyShortName(
                        (isHorizontal ? "CASA_" : "FLAT_") + String.format("%03d", i + 1)
                );
                p.setPropertyType(isHorizontal ? PropertyType.CASA : PropertyType.FLAT);
                p.setPropertyId(localCounter);
                p.setPropertyName("NÃO CADASTRADO");
                p.setAccountableBalance(BigDecimal.ZERO);
                p.setAvailableBalance(BigDecimal.ZERO);
                p.setCreatedAt(now);
                p.setCreatedBy(savedAdmin.getUuid());
                p.setBlock(block);
                p.setComplex(savedComplex);

                allProperties.add(p);
            }
        }

        // Salvar unidades em batch (modifica tua repository para suportar)
        propertyRepository.saveAll(allProperties);


        // -------------------------------
        // 7. Enviar OTP
        // -------------------------------
        try {
            emailSender.sendOtp(savedAdmin);
        } catch (Exception e) {
            LOG.error("Erro ao enviar OTP para {} : {}", savedAdmin.getEmail(), e.getMessage(), e);
        }

        return savedComplex;
    }

    /**
     * Valida o OTP enviado ao email do utilizador.
     *
     * @param email Email do utilizador
     * @param otp Código OTP enviado
     * @return User validado e ativado
     */
    @Transactional
    public User validateOtp(String email, String otp) {

        // 🔹 1. Encontrar o utilizador
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        // 🔹 2. Apenas usuários pendentes podem validar OTP
        if (!UserStatus.PENDING_OTP_VERIFICATION.name().equals(user.getStatus())) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST,
                    "Este utilizador não está pendente de verificação por OTP");
        }

        // 🔹 3. Validar se OTP existe
        if (user.getOtpCode() == null) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST,
                    "Nenhum código OTP foi gerado para este utilizador");
        }

        // 🔹 4. Validar código OTP
        if (!user.getOtpCode().equals(otp)) {
            throw new HttpStatusException(HttpStatus.UNAUTHORIZED, "Código OTP inválido");
        }

        // 🔹 5. Verificar expiração
        Date now = DateUtils.getCurrentDate();
        if (user.getOtpExpiry() == null || now.after(user.getOtpExpiry())) {
            throw new HttpStatusException(HttpStatus.UNAUTHORIZED, "O código OTP expirou");
        }

        // 🔹 6. Ativar utilizador
        user.setStatus(UserStatus.ACTIVE.name());
        user.setOtpCode(null);
        user.setOtpExpiry(null);
        user.setUpdatedAt(now);
        user.setUpdatedBy(user.getUuid());

        return userRepository.update(user);
    }

    public Page<Complex> findByUuids(List<String> complexUuids, Pageable pageable) {
        return complexRepository.findActiveByUuidIn(complexUuids, pageable);
    }

    @Transactional
    public void changeComplexAdministrator(User newAdmin, Complex complex, User loggedUser) {

        LOG.info("Changing admin for Complex {} to User {}",
                complex.getUuid(), newAdmin.getUuid());

        // 1️⃣ Carregar todas as associações user-complex
        List<UserComplex> userComplexes = userComplexRepository.findByComplexUuid(complex.getUuid());

        if (userComplexes.isEmpty()) {
            throw new HttpStatusException(HttpStatus.CONFLICT,
                    "Nenhum utilizador associado ao complexo.");
        }

        // 2️⃣ Verificar se o novo admin pertence ao complexo
        UserComplex newAdminUC = userComplexes.stream()
                .filter(uc -> uc.getUser().getUuid().equals(newAdmin.getUuid()))
                .findFirst()
                .orElseThrow(() -> new HttpStatusException(HttpStatus.BAD_REQUEST,
                        "O novo administrador não pertence ao complexo."));

        // 3️⃣ Verificar status do utilizador
        if (!UserStatus.ACTIVE.name().equals(newAdmin.getStatus())) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST,
                    "O utilizador selecionado não está ativo.");
        }

        // 4️⃣ Atualizar a flag de administrador e o userType no complexo
        for (UserComplex uc : userComplexes) {
            boolean isAdmin = uc.getUser().getUuid().equals(newAdmin.getUuid());
            uc.setComplexAdministrator(isAdmin);
            uc.setUserType(UserTypeOnComplex.COMPLEX_ADMIN.name());
            uc.setUpdatedAt(DateUtils.getCurrentDate());
            uc.setUpdatedBy(loggedUser.getUuid());
            userComplexRepository.update(uc);
        }

        // 5️⃣ Atualizar o Complex
        complex.setComplexAdministratorUuid(newAdmin.getUuid());
        complex.setComplexAdministratorName(
                newAdmin.getFirstName() + " " + newAdmin.getLastName()
        );
        complex.setUpdatedAt(DateUtils.getCurrentDate());
        complex.setUpdatedBy(loggedUser.getUuid());
        complexRepository.update(complex);

        LOG.info("Complex {} administrator successfully changed to {}",
                complex.getUuid(), newAdmin.getUuid());
    }

}
