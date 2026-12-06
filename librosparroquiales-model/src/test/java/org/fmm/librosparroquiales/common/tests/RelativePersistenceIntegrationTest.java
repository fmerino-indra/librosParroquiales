package org.fmm.librosparroquiales.common.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.Relative;
import org.fmm.librosparroquiales.common.model.baptism.Father;
import org.fmm.librosparroquiales.common.repository.PersonRepository;
import org.fmm.librosparroquiales.common.repository.RelativeRepository;
import org.fmm.librosparroquiales.common.testconfig.LibrosParroquialesCommonEntityTestConfiguration;
import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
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
class RelativePersistenceIntegrationTest {

    @Autowired
    private PersonRepository personRepository;
    @Autowired
    private RelativeRepository relativeRepository;
    @Autowired
    private org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager entityManager;

    @Test
    void persistsRelativeWithRequiredPersonDataAndReloadsBoth() {
        Person person = createPerson();
        person = personRepository.saveAndFlush(person);
        Integer personId = person.getId();

        Father father = new Father();
        father.setPersonData(person);
        father.setBirthLocation("Synthetic birthplace");
        Father saved = (Father) relativeRepository.saveAndFlush(father);
        Integer fatherId = saved.getId();

        entityManager.clear();
        Relative reloaded = relativeRepository.findById(fatherId).orElseThrow();

        assertEquals(personId, reloaded.getPersonData().getId());
        assertEquals("Synthetic Person", reloaded.getPersonData().getName());
        assertEquals("Synthetic birthplace", reloaded.getBirthLocation());
    }

    @Test
    void rejectsRelativeWithoutPersonData() {
        Father father = new Father();
        assertThrows(RuntimeException.class, () -> relativeRepository.saveAndFlush(father));
    }

    @Test
    void persistsPersonWithoutRelative() {
        Person saved = personRepository.saveAndFlush(createPerson());

        assertTrue(relativeRepository.findAll().isEmpty());
        assertTrue(personRepository.findById(saved.getId()).isPresent());
    }

    private Person createPerson() {
        Person person = new Person();
        person.setName("Synthetic Person");
        person.setSurname1("Test");
        person.setSurname2("Relative");
        person.setGender(GenderEnum.M);
        person.setMarried(false);
        return person;
    }
}
