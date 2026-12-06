package org.fmm.librosparroquiales.common.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.common.model.Parish;
import org.fmm.librosparroquiales.common.model.ParishPriest;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.repository.ParishPriestRepository;
import org.fmm.librosparroquiales.common.repository.ParishRepository;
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
class ParishPersistenceIntegrationTest {

    @Autowired
    private ParishRepository parishRepository;
    @Autowired 
    private ParishPriestRepository parishPriestRepository;

    @Autowired
    private org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager entityManager;

    @Test
    void persistsAndReloadsParishWithAddress() {
        Address address = new Address();
        address.setStreetName("Test Street");
        address.setStreetNumber("1");
        address.setPostalCode("00000");
        address.setCity("Test City");
        address.setProvince("Test Province");
        address.setCountry("Test Country");

        Parish parish = new Parish();
        parish.setName("Synthetic Parish");
        parish.setAddress(address);

        Parish saved = parishRepository.saveAndFlush(parish);
        entityManager.clear();
        Parish reloaded = parishRepository.findById(saved.getId()).orElseThrow();

        assertNotNull(reloaded.getId());
        assertEquals("Synthetic Parish", reloaded.getName());
        assertEquals("Test Street", reloaded.getAddress().getStreetName());
    }

    @Test
    void persistsAndReloadsActivePriestForParish() {
        Parish parish = new Parish();
        parish.setName("Priest Test Parish");
        parish.setAddress(createAddress());
        parish = parishRepository.saveAndFlush(parish);

        Person priestPerson = new Person();
        priestPerson.setName("Synthetic Priest");
        priestPerson.setSurname1("Test");
        priestPerson.setSurname2("Person");
        priestPerson.setGender(GenderEnum.M);
        priestPerson.setMarried(false);

        ParishPriest priest = new ParishPriest();
        priest.setPersonData(priestPerson);
        parish.addParishPriest(priest);
        parishPriestRepository.save(priest);
        
        parishRepository.flush();
        Integer parishId = parish.getId();

        entityManager.clear();
        Parish reloaded = parishRepository.findFullParish(parishId).orElseThrow();

        assertNotNull(reloaded.getParishPriestActive());
        assertTrue(reloaded.getParishPriestActive().isActive());
        assertEquals("Synthetic Priest", reloaded.getParishPriestActive().getPersonData().getName());
    }

    private Address createAddress() {
        Address address = new Address();
        address.setStreetName("Test Street");
        address.setStreetNumber("1");
        address.setPostalCode("00000");
        address.setCity("Test City");
        address.setProvince("Test Province");
        address.setCountry("Test Country");
        return address;
    }
}
