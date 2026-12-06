package org.fmm.librosparroquiales.common.tests;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.common.model.Parish;
import org.fmm.librosparroquiales.common.repository.ParishRepository;
import org.fmm.librosparroquiales.common.testconfig.LibrosParroquialesCommonEntityTestConfiguration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

@Tag("integration")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ContextConfiguration(classes = LibrosParroquialesCommonEntityTestConfiguration.class)
class LibrosParroquialesParishInsertionsTests {

    @Autowired
    private ParishRepository parishRepository;

    @Test
    void savesAndReadsParishWithAddressCreatedByThisTest() {
        Address address = new Address();
        address.setStreetName("Test Street");
        address.setStreetNumber("1");
        address.setPostalCode("00000");
        address.setCity("Test City");
        address.setProvince("Test Province");
        address.setCountry("Test Country");

        Parish parish = new Parish();
        parish.setName("Test Parish");
        parish.setAddress(address);

        Parish saved = parishRepository.save(parish);

        assertNotNull(saved.getId());
        assertTrue(parishRepository.findById(saved.getId()).isPresent());
    }
}
