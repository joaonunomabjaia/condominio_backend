package com.tres_m.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.tres_m.base.BaseService;
import com.tres_m.dto.UserDTO;
import com.tres_m.entity.District;
import com.tres_m.entity.User;
import com.tres_m.enums.UserPlatform;
import com.tres_m.repositories.UserRepository;
import com.tres_m.util.DateUtils;
import com.tres_m.util.LifeCycleStatus;
import com.tres_m.util.Utilities;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.multipart.CompletedFileUpload;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Singleton
public class UserService extends BaseService {

    private final UserRepository userRepository;
    private final DistrictService districtService;

    public UserService(UserRepository userRepository, DistrictService districtService) {
        this.userRepository = userRepository;
        this.districtService = districtService;
    }

    public List<User> findAll(@Nullable Pageable pageable) {
        return userRepository.findAll();
    }

    public Optional<User> findByUuid(String uuid) {
        return userRepository.findByUuid(uuid);
    }

    @Transactional
    public User create(User user) {

        user.setCreatedAt(DateUtils.getCurrentDate());
//        user.setUuid(Utilities.generateUUID());
        user.setCreatedBy("SYSTEM");

        user.setStatus(user.getStatus());

        user.setSalt(Utilities.generateSalt());
        user.setPassword(Utilities.encryptPassword(user.getPassword(), user.getSalt()));
//        user.setDistrict(district);

        return userRepository.save(user);
    }

    @jakarta.transaction.Transactional
    public User update(UserDTO userDTO) throws JsonProcessingException {

        District district = districtService.findByUuid(userDTO.getDistrict().getUuid())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Distrito não encontrado: " + userDTO.getDistrict().getId()));

        User user = userRepository.findByUuid(userDTO.getUuid())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario não encontrado: " + userDTO.getUuid()));

        user.setUpdatedAt(DateUtils.getCurrentDate());
        user.setUpdatedBy(user.getUuid());

        if (userDTO.getPassword().isEmpty()) {
            // O user nao trocou password
        } else {
            user.setSalt(Utilities.generateSalt());
            user.setPassword(Utilities.encryptPassword(userDTO.getPassword(), user.getSalt()));
        }

        user.setUsername(userDTO.getUsername());
        user.setBirthdate(userDTO.getBirthdate());
        user.setDistrict(district);
        user.setSex(userDTO.getSex());

        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());

        user.setBairroOuLocalidade(userDTO.getBairroOuLocalidade());
        user.setLatitude(userDTO.getLatitude());
        user.setLongitude(userDTO.getLongitude());

        user.setPhone(userDTO.getPhone());
        user.setAlternativePhone(userDTO.getAlternativePhone());

        return userRepository.update(user);
    }

    @jakarta.transaction.Transactional
    public User update(User user) {
        Optional<User> existing = userRepository.findByUuid(user.getUuid());
        if (existing.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        User toUpdate = existing.get();
        toUpdate.setUsername(user.getUsername());
        toUpdate.setPassword(user.getPassword());
        toUpdate.setStatus(user.getStatus());

        // Campos herdados de Person (agora separados)
        toUpdate.setFirstName(user.getFirstName());
        toUpdate.setLastName(user.getLastName());
        toUpdate.setSex(user.getSex());
        toUpdate.setBirthdate(user.getBirthdate());

        toUpdate.setBairroOuLocalidade(user.getBairroOuLocalidade());
        toUpdate.setLatitude(user.getLatitude());
        toUpdate.setLongitude(user.getLongitude());

        toUpdate.setPhone(user.getPhone());
        toUpdate.setAlternativePhone(user.getAlternativePhone());

        toUpdate.setUpdatedAt(DateUtils.getCurrentDate());
        toUpdate.setUpdatedBy(user.getUpdatedBy());

        return userRepository.update(toUpdate);
    }


    @Transactional
    public void delete(String uuid) {
        Optional<User> existing = userRepository.findByUuid(uuid);
        existing.ifPresent(userRepository::delete);
    }

    public Optional<User> getByUserName(String identity) {
        return userRepository.findByUsername(identity);
    }

    public Optional<User> getByUuid(String uuid) {
        return userRepository.findByUuid(uuid);
    }

    @io.micronaut.transaction.annotation.Transactional
    public String uploadPerfil(User user, CompletedFileUpload imagem) {
        try {
            if (imagem == null || imagem.getBytes().length == 0) {
                throw new IllegalArgumentException("Imagem inválida ou vazia.");
            }

            // Lê os bytes da imagem
            byte[] imagemBytes = imagem.getBytes();

            // Atualiza o campo profileImage
            user.setProfileImage(imagemBytes);
            user.setUpdatedAt(DateUtils.getCurrentDate());
            user.setUpdatedBy(user.getUuid());

            // Salva no banco
            userRepository.update(user);

            return "Imagem de perfil salva com sucesso.";

        } catch (IOException e) {
            throw new RuntimeException("Erro ao processar imagem: " + e.getMessage(), e);
        }
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
