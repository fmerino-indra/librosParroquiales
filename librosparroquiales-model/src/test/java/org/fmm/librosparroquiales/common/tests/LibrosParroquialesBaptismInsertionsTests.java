package org.fmm.librosparroquiales.common.tests;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;

import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.BaptismalCandidate;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.repository.BaptismRequestRepository;
import org.fmm.librosparroquiales.common.repository.BaptismalCandidateRepository;
import org.fmm.librosparroquiales.common.testconfig.LibrosParroquialesCommonEntityTestConfiguration;
import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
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
class LibrosParroquialesBaptismInsertionsTests {

    @Autowired
    private BaptismalCandidateRepository baptismalCandidateRepository;
    @Autowired
    private BaptismRequestRepository baptismRequestRepository;

    @Test
    void insertsCandidateAndBaptismRequestWithIsolatedFixture() {
        BaptismalCandidate candidate = new BaptismalCandidate();
        Person person = candidate.getPersonData();
        person.setName("Integration");
        person.setSurname1("Test");
        person.setSurname2("Candidate");
        person.setGender(GenderEnum.F);
        person.setBirthday(LocalDate.of(2021, 3, 4));
        candidate.setBirthLocation("Synthetic location");
        candidate.setActive(true);
        candidate = baptismalCandidateRepository.save(candidate);

        BaptismRequest request = new BaptismRequest(candidate);
        request.setAppointment(LocalDate.of(2021, 4, 5));
        BaptismRequest saved = baptismRequestRepository.save(request);

        assertNotNull(candidate.getId());
        assertNotNull(saved.getId());
        assertNotNull(baptismRequestRepository.findById(saved.getId()).orElse(null));
    }
}
