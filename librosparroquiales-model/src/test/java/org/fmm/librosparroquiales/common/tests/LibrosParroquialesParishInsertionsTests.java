package org.fmm.librosparroquiales.common.tests;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.common.model.Parish;
import org.fmm.librosparroquiales.common.model.ParishPriest;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.repository.AddressRepository;
import org.fmm.librosparroquiales.common.repository.ParishPriestRepository;
import org.fmm.librosparroquiales.common.repository.ParishRepository;
import org.fmm.librosparroquiales.common.repository.PersonRepository;
import org.fmm.librosparroquiales.common.testconfig.LibrosParroquialesCommonEntityTestConfiguration;
import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;

@Tag("old-integration")
@Rollback(false)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(classes = LibrosParroquialesCommonEntityTestConfiguration.class)
class LibrosParroquialesParishInsertionsTests {

    @Autowired private ParishRepository parishRepository;
    @Autowired private AddressRepository addressRepository;
    @Autowired private ParishPriestRepository parishPriestRepository;
    @Autowired private PersonRepository personRepository;

    @Test
    void addMasterTypes() {
        Address address = new Address();
        address.setStreetName("Plaza Peña Gudina");
        address.setStreetNumber("1");
        address.setPostalCode("28018");
        address.setCity("Madrid");
        address.setProvince("Madrid");
        address.setCountry("España");
        address = addressRepository.save(address);

        Parish parish = new Parish();
        parish.setName("San Pedro Regalado y San José de Calasanz");
        parish.setAddress(address);
        parish.setTfno("917862230");
        parish = parishRepository.save(parish);
        assertNotNull(parish.getId());

        Person person = new Person();
        person.setName("Edgar Pablo");
        person.setSurname1("Mena");
        person.setSurname2("Alcázar");
        person.setGender(GenderEnum.M);
        person.setMarried(false);
        person = personRepository.save(person);

        ParishPriest priest = new ParishPriest();
        priest.setActive(true);
        priest.setPersonData(person);
        priest.setParish(parish);
        assertTrue(parishPriestRepository.save(priest).getActive());
    }
}
