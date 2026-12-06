package org.fmm.librosparroquiales.common.tests;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.baptism.Father;
import org.fmm.librosparroquiales.common.repository.BaptismRequestRepository;
import org.fmm.librosparroquiales.common.repository.PersonRepository;
import org.fmm.librosparroquiales.common.repository.RelativeRepository;
import org.fmm.librosparroquiales.common.testconfig.LibrosParroquialesCommonEntityTestConfiguration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;

@Tag("old-integration")
@Rollback(false)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(classes = LibrosParroquialesCommonEntityTestConfiguration.class)
class LibrosParroquialesQueryTests {

    @Autowired private Environment environment;
    @Autowired private RelativeRepository relativeRepository;
    @Autowired private PersonRepository personRepository;
    @Autowired private BaptismRequestRepository baptismRequestRepository;

    void testConfig() {
        assertNotNull(environment.getProperty("server.port"), "Las propiedades no se han cargado");
    }

    void testInvitationByPerson() {
        Person person = personRepository.findFullPerson(13);
        assertNotNull(person);
        Father father = relativeRepository.findFullFatherByName("Félix", "Merino");
        assertNotNull(father);
    }

    @Test
    void getBaptismRequest() {
        String criterio = "Félix";
        LocalDate from = LocalDate.of(2010, 1, 1);
        Pageable pageable = PageRequest.of(0, 20);
        Page<BaptismRequest> results = baptismRequestRepository
                .listBaptismRequestByCriterioAndDate(criterio, from, null, pageable);
        assertNotNull(results);
        assertTrue(results.getTotalElements() > 0);
        criterio = "merino";
        results = baptismRequestRepository.listBaptismRequestByCriterioAndDate(criterio, from, null, pageable);
        assertNotNull(results);
        assertTrue(results.getTotalElements() > 0);
    }
}
