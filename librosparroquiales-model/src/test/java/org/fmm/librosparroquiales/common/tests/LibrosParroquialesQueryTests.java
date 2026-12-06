package org.fmm.librosparroquiales.common.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ContextConfiguration;

@Tag("integration")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ContextConfiguration(classes = LibrosParroquialesCommonEntityTestConfiguration.class)
class LibrosParroquialesQueryTests {

    @Autowired
    private BaptismRequestRepository baptismRequestRepository;
    @Autowired
    private BaptismalCandidateRepository baptismalCandidateRepository;

    @Test
    void findsRequestsByCandidateNameAndDateUsingTestCreatedData() {
        BaptismalCandidate candidate = new BaptismalCandidate();
        Person person = candidate.getPersonData();
        person.setName("Unit");
        person.setSurname1("Test");
        person.setSurname2("Candidate");
        person.setGender(GenderEnum.M);
        person.setBirthday(LocalDate.of(2020, 1, 2));
        candidate.setBirthLocation("Test location");
        candidate = baptismalCandidateRepository.save(candidate);

        BaptismRequest request = new BaptismRequest(candidate);
        request.setAppointment(LocalDate.of(2020, 2, 3));
        baptismRequestRepository.save(request);

        Page<BaptismRequest> page = baptismRequestRepository.listBaptismRequestByCriterioAndDate(
                "Unit Test", LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31), PageRequest.of(0, 20));

        assertNotNull(page);
        assertEquals(1, page.getTotalElements());
        assertEquals(request.getId(), page.getContent().get(0).getId());
    }
}
