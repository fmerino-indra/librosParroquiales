package org.fmm.librosparroquiales.common.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.BaptismalCandidate;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.baptism.Father;
import org.fmm.librosparroquiales.common.repository.BaptismRequestRepository;
import org.fmm.librosparroquiales.common.repository.BaptismalCandidateRepository;
import org.fmm.librosparroquiales.common.repository.PersonRepository;
import org.fmm.librosparroquiales.common.repository.RelativeRepository;
import org.fmm.librosparroquiales.common.testconfig.LibrosParroquialesCommonEntityTestConfiguration;
import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

@Tag("integration")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ContextConfiguration(classes = LibrosParroquialesCommonEntityTestConfiguration.class)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:lp-integration;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class BaptismRequestPersistenceIntegrationTest {

    @Autowired
    private BaptismalCandidateRepository baptismalCandidateRepository;
    @Autowired
    private BaptismRequestRepository baptismRequestRepository;
    @Autowired
    private PersonRepository personRepository;
    @Autowired
    private RelativeRepository relativeRepository;
    @Autowired
    private org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager entityManager;

    @Test
    void persistsRequestWithoutOptionalRelatives() {
        BaptismalCandidate candidate = createCandidate();
        BaptismRequest request = new BaptismRequest(candidate);
        request.setAppointment(LocalDate.of(2021, 4, 5));

        BaptismRequest saved = baptismRequestRepository.saveAndFlush(request);
        entityManager.clear();
        BaptismRequest reloaded = baptismRequestRepository.findById(saved.getId()).orElseThrow();

        assertEquals(candidate.getId(), reloaded.getCandidate().getId());
        assertTrue(reloaded.getFather() == null);
        assertTrue(reloaded.getMother() == null);
        assertTrue(reloaded.getFatherGrandFather() == null);
        assertTrue(reloaded.getFatherGrandMother() == null);
        assertTrue(reloaded.getMotherGrandFather() == null);
        assertTrue(reloaded.getMotherGrandMother() == null);
    }

    @Test
    void persistsAndReloadsRequestWithFatherAndRelatedPerson() {
        BaptismalCandidate candidate = createCandidate();
        Person fatherPerson = createPerson("Synthetic Father", GenderEnum.M);
        fatherPerson = personRepository.saveAndFlush(fatherPerson);

        Father father = new Father();
        father.setPersonData(fatherPerson);
        father.setBirthLocation("Synthetic birthplace");
        father = relativeRepository.saveAndFlush(father);

        BaptismRequest request = new BaptismRequest(candidate);
        request.setFather(father);
        request.setAppointment(LocalDate.of(2021, 4, 5));
        BaptismRequest saved = baptismRequestRepository.saveAndFlush(request);
        Integer fatherId = father.getId();
        Integer personId = fatherPerson.getId();
        entityManager.clear();

        BaptismRequest reloadedRequest = baptismRequestRepository.findById(saved.getId()).orElseThrow();
        Father reloadedFather = relativeRepository.findFullFatherById(fatherId);

        assertNotNull(reloadedRequest.getFather());
        assertEquals(fatherId, reloadedRequest.getFather().getId());
        assertNotNull(reloadedFather);
        assertEquals(personId, reloadedFather.getPersonData().getId());
        assertEquals("Synthetic Father", reloadedFather.getPersonData().getName());
    }

    @Test
    void personCanExistWithoutRelative() {
        Person person = personRepository.saveAndFlush(createPerson("Person Only", GenderEnum.F));

        assertNotNull(person.getId());
        assertTrue(relativeRepository.findAll().isEmpty());
        assertTrue(personRepository.findById(person.getId()).isPresent());
    }

    @Test
    void rejectsRelativeWithoutRequiredPersonData() {
        Father father = new Father();
        assertThrows(RuntimeException.class, () -> relativeRepository.saveAndFlush(father));
    }

    private BaptismalCandidate createCandidate() {
        BaptismalCandidate candidate = new BaptismalCandidate();
        Person person = candidate.getPersonData();
        person.setName("Integration");
        person.setSurname1("Test");
        person.setSurname2("Candidate");
        person.setGender(GenderEnum.F);
        person.setBirthday(LocalDate.of(2021, 3, 4));
        candidate.setBirthLocation("Synthetic location");
        candidate.setActive(true);
        return baptismalCandidateRepository.saveAndFlush(candidate);
    }

    private Person createPerson(String name, GenderEnum gender) {
        Person person = new Person();
        person.setName(name);
        person.setSurname1("Synthetic");
        person.setSurname2("Test");
        person.setGender(gender);
        person.setBirthday(LocalDate.of(1980, 1, 1));
        return person;
    }
}
