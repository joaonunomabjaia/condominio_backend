package com.tres_m.services;

import com.tres_m.base.BaseService;
import com.tres_m.dto.PersonDTO;
import com.tres_m.entity.Person;
import com.tres_m.entity.User;
import com.tres_m.error.RecordInUseException;
import com.tres_m.repositories.PersonRepository;
import com.tres_m.util.DateUtils;
import com.tres_m.util.LifeCycleStatus;
import com.tres_m.util.Utilities;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

import java.util.Optional;

@Singleton
public class PersonService extends BaseService {

    private final PersonRepository personRepository;
    private final DistrictService districtService;

    public PersonService(PersonRepository personRepository, DistrictService districtService) {
        this.personRepository = personRepository;
        this.districtService = districtService;
    }

    public Optional<Person> findByUuid(String uuid) {
        return personRepository.findByUuid(uuid);
    }

    @Transactional
    public Person create(PersonDTO personDTO, User user) {
        Person person = new Person();
        person.setFirstName(personDTO.getFirstName());
        person.setLastName(personDTO.getLastName());
        person.setSex(personDTO.getSex());
        person.setBirthdate(personDTO.getBirthdate());
        person.setPhone(personDTO.getPhone());
        person.setDistrict(
                districtService.findByUuid(personDTO.getDistrict().getUuid())
                        .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Distrito não encontrado"))
        );
        person.setBairroOuLocalidade(personDTO.getBairroOuLocalidade());
        person.setLatitude(personDTO.getLatitude());
        person.setLongitude(personDTO.getLongitude());
        person.setUuid(Utilities.generateUUID());
        person.setCreatedAt(DateUtils.getCurrentDate());
        person.setCreatedBy(user.getUuid());

        return personRepository.save(person);
    }

    @Transactional
    public Person update(PersonDTO personDTO, User user) {
        Person toUpdate = personRepository.findByUuid(personDTO.getUuid())
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada"));

        toUpdate.setFirstName(personDTO.getFirstName());
        toUpdate.setLastName(personDTO.getLastName());
        toUpdate.setSex(personDTO.getSex());
        toUpdate.setBirthdate(personDTO.getBirthdate());
        toUpdate.setPhone(personDTO.getPhone());
        toUpdate.setDistrict(
                districtService.findByUuid(personDTO.getDistrict().getUuid())
                        .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Distrito não encontrado"))
        );
        toUpdate.setBairroOuLocalidade(personDTO.getBairroOuLocalidade());
        toUpdate.setLatitude(personDTO.getLatitude());
        toUpdate.setLongitude(personDTO.getLongitude());
        toUpdate.setUpdatedAt(DateUtils.getCurrentDate());
        toUpdate.setUpdatedBy(user.getUuid());

        return personRepository.update(toUpdate);
    }

    @Transactional
    public void delete(String uuid) {
        Person person = personRepository.findByUuid(uuid)
                .orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada"));

        try {
            personRepository.delete(person);
        } catch (Exception e) {
            throw new RecordInUseException("Pessoa em uso e não pode ser eliminada");
        }
    }
}
