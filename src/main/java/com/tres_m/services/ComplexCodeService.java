package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.dto.InvitationConsumeResponseDTO;
import com.tres_m.dto.InvitationRequestDTO;
import com.tres_m.dto.UserInvitedDTO;
import com.tres_m.entity.*;
import com.tres_m.enums.InvitationRoleType;
import com.tres_m.repositories.*;
import com.tres_m.util.DateUtils;
import com.tres_m.util.EmailSender;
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

import java.util.*;

@Singleton
public class ComplexCodeService extends BaseService {

    private static final Logger LOG = LoggerFactory.getLogger(ComplexCodeService.class);
    private static final int DEFAULT_EXPIRY_DAYS = 5;

    private final ComplexCodeRepository complexCodeRepository;
    private final ComplexRepository complexRepository;
    private final PropertyRepository propertyRepository;

    @Inject
    private UserRepository userRepository;

    @Inject
    private PropertyLandlordService propertyLandlordService;

    @Inject
    private UserComplexRepository userComplexRepository;

    @Inject
    private TenantService tenantService;

    @Inject
    private ComplexService complexService;

    @Inject
    private UserService userService;

    @Inject
    private EmailSender emailSender;

    public ComplexCodeService(ComplexCodeRepository complexCodeRepository,
                              ComplexRepository complexRepository,
                              PropertyRepository propertyRepository) {
        this.complexCodeRepository = complexCodeRepository;
        this.complexRepository = complexRepository;
        this.propertyRepository = propertyRepository;
    }

    /* ---------------------------------------------------
       Basic finders
       --------------------------------------------------- */
    public Optional<ComplexCode> findByUuid(String uuid) {
        if (uuid == null) return Optional.empty();
        return complexCodeRepository.findByUuid(uuid);
    }

    public Optional<ComplexCode> findByCode(String code) {
        if (code == null) return Optional.empty();
        return complexCodeRepository.findByCodeLink(code);
    }

    public List<ComplexCode> findByComplex(String complexUuid) {
        Complex complex = complexRepository.findByUuid(complexUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Complexo não encontrado"));
        return complexCodeRepository.findByComplex(complex);
    }

    /* ---------------------------------------------------
       Generate / mark-as-used
       --------------------------------------------------- */
    @Transactional
    public ComplexCode generateCode(
            String complexUuid,
            @Nullable String propertyUuid,
            InvitationRoleType invitationRoleType,
            User creator,
            Date expiryDate
    ) {
        Objects.requireNonNull(complexUuid, "complexUuid is required");
        Objects.requireNonNull(invitationRoleType, "invitationRoleType is required");
        Objects.requireNonNull(creator, "creator user is required");

        Complex complex = complexRepository.findByUuid(complexUuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Complexo não encontrado"));

        String generatedCode;
        do {
            generatedCode = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        } while (complexCodeRepository.findByCodeLink(generatedCode).isPresent());

        ComplexCode code = new ComplexCode();
        code.setCodeLink(generatedCode);
        code.setComplex(complex);
        code.setIsUsed(false);
        code.setCreatedAt(DateUtils.getCurrentDate());
        code.setCreatedBy(creator.getUuid());
        code.setExpiryDate(expiryDate);
        code.setRoleType(invitationRoleType);

        if (requiresProperty(invitationRoleType)) {
            if (propertyUuid == null) {
                throw new HttpStatusException(HttpStatus.BAD_REQUEST, "UUID da unidade é obrigatório para este tipo de convite");
            }
            Property property = propertyRepository.findByUuid(propertyUuid)
                    .filter(p -> p.getComplex().getUuid().equals(complexUuid))
                    .orElseThrow(() -> new HttpStatusException(HttpStatus.BAD_REQUEST, "Unidade não pertence ao condomínio informado"));
            code.setProperty(property);
        }

        ComplexCode saved = complexCodeRepository.save(code);
        LOG.info("Generated code {} for complex {} by user {}", saved.getCodeLink(), complexUuid, creator.getUuid());
        return saved;
    }

    @Transactional
    public ComplexCode markAsUsed(String codeLink, User user) {
        if (codeLink == null) throw new HttpStatusException(HttpStatus.BAD_REQUEST, "Código inválido");

        ComplexCode complexCode = complexCodeRepository.findByCodeLink(codeLink)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Código inválido"));

        if (Boolean.TRUE.equals(complexCode.getIsUsed())) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST, "O código já foi marcado como usado antes");
        }

        if (complexCode.getExpiryDate() != null && complexCode.getExpiryDate().before(DateUtils.getCurrentDate())) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST, "O código expirou");
        }

        complexCode.setIsUsed(true);
        complexCode.setUsedBy(user);
        complexCode.setUpdatedAt(DateUtils.getCurrentDate());
        complexCode.setUpdatedBy(user.getUuid());

        ComplexCode updated = complexCodeRepository.update(complexCode);
        LOG.info("Marked code {} as used by user {}", codeLink, user.getUuid());
        return updated;
    }

    public Page<ComplexCode> findByCreatedBy(String userUuuid, Pageable pageable) {
        return complexCodeRepository.findByCreatedBy(userUuuid, pageable);
    }

    /* ---------------------------------------------------
       Invitation creation + email sending
       --------------------------------------------------- */
    @Transactional
    public ComplexCode invitation(InvitationRequestDTO invitationRequestDTO, User creator) {
        validateInvitationRequest(invitationRequestDTO);

        InvitationRoleType invitationRoleType = InvitationRoleType.valueOf(invitationRequestDTO.getRoleName());

        Complex complex = complexRepository.findByUuid(invitationRequestDTO.getComplexUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Condomínio não encontrado"));

        Property property = null;
        if (requiresProperty(invitationRoleType)) {
            property = validateAndGetProperty(invitationRequestDTO.getPropertyUuid(), invitationRequestDTO.getComplexUuid());
        }

        // validate email
        if (invitationRequestDTO.getEmailDestination() == null || invitationRequestDTO.getEmailDestination().isBlank()) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST, "Email de destino é obrigatório");
        }

        // Reusar
        if (invitationRequestDTO.getCode() != null && !invitationRequestDTO.getCode().isBlank()) {
            ComplexCode existing = complexCodeRepository.findByCodeLink(invitationRequestDTO.getCode())
                    .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Código informado é inválido"));

            existing.setUpdatedAt(DateUtils.getCurrentDate());
            existing.setUpdatedBy(creator.getUuid());
            existing.setRoleType(invitationRoleType);
            existing.setEmailDestination(invitationRequestDTO.getEmailDestination());
            existing.setExpiryDate(DateUtils.addDaysDate(DateUtils.getCurrentDate(), DEFAULT_EXPIRY_DAYS));
            if (property != null) existing.setProperty(property);
            else existing.setProperty(null);

            ComplexCode updated = complexCodeRepository.update(existing);
            // re-send email on update
            safeSendInvitationEmail(updated, complex);
            return updated;
        }

        // Create new link or short code
        boolean isLink = invitationRequestDTO.isLink();
        String generated = generateUniqueCode(isLink);

        ComplexCode code = new ComplexCode();
        code.setCodeLink(generated);
        code.setComplex(complex);
        code.setCreatedAt(DateUtils.getCurrentDate());
        code.setCreatedBy(creator.getUuid());
        code.setIsUsed(false);
        code.setRoleType(invitationRoleType);
        code.setEmailDestination(invitationRequestDTO.getEmailDestination());
        code.setExpiryDate(DateUtils.addDaysDate(DateUtils.getCurrentDate(), DEFAULT_EXPIRY_DAYS));
        if (property != null) code.setProperty(property);

        ComplexCode saved = complexCodeRepository.save(code);
        LOG.info("Created invitation {} for email={} role={} complex={}", saved.getCodeLink(), saved.getEmailDestination(), saved.getRoleType(), complex.getUuid());

        // send email (best-effort)
        safeSendInvitationEmail(saved, complex);

        return saved;
    }

    /* ---------------------------------------------------
       Consume invitation (register user + assign roles)
       --------------------------------------------------- */
    @Transactional
    public InvitationConsumeResponseDTO consumeInvitation(UserInvitedDTO userInvited) {
        // validate input
        if (userInvited == null || userInvited.getCodeLink() == null) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST, "Código do convite é obrigatório");
        }

        ComplexCode code = complexCodeRepository.findByCodeLink(userInvited.getCodeLink())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Convite inválido"));

        Complex complex = complexService.findByUuid(userInvited.getComplexUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Condominio inválido"));

        // expiry + used checks
        if (code.getExpiryDate() != null && code.getExpiryDate().before(DateUtils.getCurrentDate())) {
            throw new HttpStatusException(HttpStatus.GONE, "Este convite expirou");
        }
        if (Boolean.TRUE.equals(code.getIsUsed())) {
            throw new HttpStatusException(HttpStatus.CONFLICT, "Este convite já foi utilizado");
        }

        String invitedEmail = code.getEmailDestination();
        Optional<User> existingUserOpt = userRepository.findByEmail(invitedEmail);

        User user = existingUserOpt.orElseGet(() -> createUser(userInvited, invitedEmail, complex));

        // associate roles and property
        assignUserToComplexOrProperty(
                user,
                code.getComplex(),
                code.getProperty(),
                code.getRoleType(),
                userInvited.isResident()
        );

        // mark as used
        code.setIsUsed(true);
        code.setUpdatedAt(DateUtils.getCurrentDate());
        code.setUpdatedBy(user.getUuid());
        code.setUsedBy(user);
        complexCodeRepository.update(code);

        InvitationConsumeResponseDTO response = new InvitationConsumeResponseDTO();
        response.setStatus("SUCCESS");
        response.setMessage("Convite aceite com sucesso. Acesso concedido.");
        response.setUserUuid(user.getUuid());
        LOG.info("Invitation {} consumed by user {}", code.getCodeLink(), user.getUuid());
        return response;
    }

    /* ---------------------------------------------------
       Helpers
       --------------------------------------------------- */

    private void validateInvitationRequest(InvitationRequestDTO dto) {
        if (dto == null) throw new HttpStatusException(HttpStatus.BAD_REQUEST, "Payload inválido");
        if (dto.getRoleName() == null) throw new HttpStatusException(HttpStatus.BAD_REQUEST, "O tipo de convite (roleName) é obrigatório");
        try {
            InvitationRoleType.valueOf(dto.getRoleName());
        } catch (IllegalArgumentException e) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST, "Role de convite inválida");
        }
        if (dto.getComplexUuid() == null) throw new HttpStatusException(HttpStatus.BAD_REQUEST, "UUID do condomínio é obrigatório");
    }

    private boolean requiresProperty(InvitationRoleType role) {
        return Set.of(
                InvitationRoleType.PROPERTY_LANDLORD,
                InvitationRoleType.TENANT,
                InvitationRoleType.WORKER
        ).contains(role);
    }

    private Property validateAndGetProperty(String propertyUuid, String complexUuid) {
        if (propertyUuid == null) throw new HttpStatusException(HttpStatus.BAD_REQUEST, "UUID da unidade é obrigatório para este tipo de convite");
        return propertyRepository.findByUuid(propertyUuid)
                .filter(p -> p.getComplex() != null && p.getComplex().getUuid().equals(complexUuid))
                .orElseThrow(() -> new HttpStatusException(HttpStatus.BAD_REQUEST, "Unidade não pertence ao condomínio informado"));
    }

    private String generateUniqueCode(boolean isLink) {
        String generated;
        if (isLink) {
            do {
                generated = UUID.randomUUID().toString().replace("-", "");
            } while (complexCodeRepository.findByCodeLink(generated).isPresent());
        } else {
            do {
                generated = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
            } while (complexCodeRepository.findByCodeLink(generated).isPresent());
        }
        return generated;
    }

    private void safeSendInvitationEmail(ComplexCode code, Complex complex) {
        try {
            String frontendUrl = System.getProperty("app.frontend.url", "http://localhost:9000");

            String roleFriendly = roleToFriendlyName(code.getRoleType());

            emailSender.sendInvitationEmail(
                    code.getEmailDestination(),
                    complex.getComplexName(),
                    roleFriendly,
                    code.getCodeLink(),
                    frontendUrl
            );

            LOG.info("Invitation email sent to {}", code.getEmailDestination());
        } catch (Exception e) {
            LOG.error("Failed to send invitation email to {} : {}", code.getEmailDestination(), e.getMessage(), e);
        }
    }

    private String roleToFriendlyName(InvitationRoleType role) {
        switch(role) {
            case COMPLEX_ADMIN: return "Administrador do Condomínio";
            case PROPERTY_LANDLORD: return "Proprietário";
            case TENANT: return "Inquilino";
            case WORKER: return "Empregado";
            default: return role.name();
        }
    }

    private User createUser(UserInvitedDTO userInvited, String invitedEmail, Complex complex) {
        if (userInvited == null) throw new HttpStatusException(HttpStatus.BAD_REQUEST, "Dados do utilizador são obrigatórios");

        User user = new User();
        user.setFirstName(userInvited.getFirstName());
        user.setLastName(userInvited.getLastName());
        user.setEmail(invitedEmail);
        user.setAlternativePhone(userInvited.getAltPhone());
        user.setPhone(userInvited.getPhone());
        user.setUsername(invitedEmail);

        if (userInvited.isUsePhoneAsUsername() && userInvited.getPhone() != null && !userInvited.getPhone().isBlank()) {
            user.setUsername(userInvited.getPhone());
        }

        user.setShouldResetPassword(true);
        user.setStatus("ACTIVE");

        user.setBirthdate(userInvited.getBirthdate());

        if (complex != null && complex.getDistrict() != null) {
            user.setDistrict(complex.getDistrict());
        }

        if (userInvited.getPassword() == null || userInvited.getConfirmPassword() == null) {
            throw new HttpStatusException(HttpStatus.BAD_REQUEST, "Password e confirmação são obrigatórios");
        }
        if (!userInvited.getPassword().equals(userInvited.getConfirmPassword())) {
            throw new HttpStatusException(HttpStatus.CONFLICT, "O password nao confere");
        }
        user.setPassword(userInvited.getPassword());

        User created = userService.create(user);
        LOG.info("Created new user {} (email={})", created.getUuid(), created.getEmail());
        return created;
    }

    public void assignUserToComplexOrProperty(
            User user,
            Complex complex,
            Property property,
            InvitationRoleType role,
            boolean isResident
    ) {
        UserComplex uc = new UserComplex();
        uc.setUserType(role.name());
        uc.setComplex(complex);
        uc.setUser(user);
        uc.setCreatedAt(DateUtils.getCurrentDate());
        uc.setCreatedBy(user.getUuid());

        switch (role) {
            case COMPLEX_ADMIN:
                userComplexRepository.save(uc);
                break;
            case PROPERTY_LANDLORD:
                if (property == null)
                    throw new HttpStatusException(HttpStatus.BAD_REQUEST, "Propriedade obrigatória para landlord");

                uc.setProperty(property);
                uc.setPropertyAdministrator(true);

                // Registrar landlord
                PropertyLandlord landlord = new PropertyLandlord();
                landlord.setIsResident(isResident);
                landlord.setStartDate(DateUtils.getCurrentDate());
                propertyLandlordService.create(landlord, property, user);


                if(!property.getHasOwner()) {
                    property.setPropertyName(user.getFirstName() + ' ' + user.getLastName());
                    property.setHasOwner(true);
                    property.setOwnerUuid(user.getUuid());
                }

                boolean mustCreateTenant = false;

                // Se for residente → também vira tenant
                if (isResident) {
                    mustCreateTenant = true;
                    property.setHasTenant(true);
                    property.setTenantUuid(user.getUuid());

                    property.setTenantName(user.getFirstName() + " " + user.getLastName());
                }

                // Atualização final da property
                property.setUpdatedAt(DateUtils.getCurrentDate());
                property.setUpdatedBy(user.getUuid());
                propertyRepository.update(property);

                if (mustCreateTenant) {
                    Tenant tenant = new Tenant();
                    tenant.setStartDate(DateUtils.getCurrentDate());
                    tenantService.create(tenant, property, user, null, null, user);
                }

                userComplexRepository.save(uc);
                break;

            case TENANT:
                if (property == null) {
                    throw new HttpStatusException(HttpStatus.BAD_REQUEST, "Propriedade obrigatória para tenant");
                }

                // 🔒 NÃO PODE TER TENANT SEM LANDLORD
                if (!Boolean.TRUE.equals(property.getHasOwner())) {
                    throw new HttpStatusException(
                            HttpStatus.CONFLICT,
                            "A unidade ainda não possui um proprietário. Não é possível adicionar um inquilino."
                    );
                }

                uc.setProperty(property);

                // Criar tenant
                Tenant tenantObj = new Tenant();
                tenantObj.setStartDate(DateUtils.getCurrentDate());
                tenantService.create(tenantObj, property, user, null, null, user);

                // Atualizações da property
                if(!property.getHasTenant()) {
                    property.setHasTenant(true);
                    property.setTenantUuid(user.getUuid());
                    property.setTenantName(user.getFirstName() + " " + user.getLastName());
                }
                property.setUpdatedAt(DateUtils.getCurrentDate());
                property.setUpdatedBy(user.getUuid());
                propertyRepository.update(property);

                userComplexRepository.save(uc);
                break;

            case WORKER:
                if (property == null) throw new HttpStatusException(HttpStatus.BAD_REQUEST, "Propriedade obrigatória para worker");
                uc.setProperty(property);
                userComplexRepository.save(uc);
                break;
            default:
                throw new IllegalStateException("Role não suportada: " + role);
        }

        LOG.info("Assigned user {} as {} for complex {} property {}", user.getUuid(), role.name(),
                complex != null ? complex.getUuid() : "null", property != null ? property.getUuid() : "null");
    }
}
