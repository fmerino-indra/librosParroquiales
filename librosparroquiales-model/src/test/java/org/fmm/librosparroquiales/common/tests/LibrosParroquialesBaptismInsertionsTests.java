package org.fmm.librosparroquiales.common.tests;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;

import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.BaptismalCandidate;
import org.fmm.librosparroquiales.common.model.Person;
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
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;

@Tag("old-integration")
@Rollback(false)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(classes = LibrosParroquialesCommonEntityTestConfiguration.class)
class LibrosParroquialesBaptismInsertionsTests {

    @Autowired private BaptismalCandidateRepository candidateRepository;
    @Autowired private BaptismRequestRepository requestRepository;
    @Autowired private PersonRepository personRepository;
    @Autowired private RelativeRepository relativeRepository;

    @Test
    void addTeresaBaptism() {
        BaptismalCandidate candidate = new BaptismalCandidate();
        Person person = candidate.getPersonData();
        person.setName("Teresa");
        person.setSurname1("Synthetic");
        person.setSurname2("Integration");
        person.setGender(GenderEnum.F);
        person.setBirthday(LocalDate.of(2012, 8, 23));
        candidate.setBirthLocation("Synthetic location");
        candidate.setActive(true);
        candidate = candidateRepository.save(candidate);

        BaptismRequest request = new BaptismRequest(candidate);
        request.setAppointment(LocalDate.of(2021, 4, 5));
        assertNotNull(requestRepository.save(request));
    }
}
