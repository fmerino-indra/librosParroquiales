package org.fmm.librosparroquiales.common.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
class BaptismRequestRepositoryIntegrationTest {

    @Autowired
    private BaptismRequestRepository baptismRequestRepository;
    @Autowired
    private BaptismalCandidateRepository baptismalCandidateRepository;

    @Test
    void findsCandidateByFullNameIgnoringCase() {
        BaptismRequest request = saveRequest("Unit", "Test", "Candidate", LocalDate.of(2020, 2, 3));

        Page<BaptismRequest> page = baptismRequestRepository.listBaptismRequestByCriterioAndDate(
                "uNiT tEsT", null, null, PageRequest.of(0, 20));

        assertEquals(1, page.getTotalElements());
        assertEquals(request.getId(), page.getContent().get(0).getId());
    }

    @Test
    void includesRequestsOnFromAndToDateBoundaries() {
        saveRequest("Range", "Test", "Before", LocalDate.of(2020, 1, 9));
        BaptismRequest fromBoundary = saveRequest("Range", "Test", "From", LocalDate.of(2020, 1, 10));
        BaptismRequest toBoundary = saveRequest("Range", "Test", "To", LocalDate.of(2020, 1, 20));
        saveRequest("Range", "Test", "After", LocalDate.of(2020, 1, 21));

        Page<BaptismRequest> page = baptismRequestRepository.listBaptismRequestByCriterioAndDate(
                "Range Test", LocalDate.of(2020, 1, 10), LocalDate.of(2020, 1, 20), PageRequest.of(0, 20));

        assertEquals(2, page.getTotalElements());
        assertTrue(page.getContent().stream().anyMatch(result -> result.getId().equals(fromBoundary.getId())));
        assertTrue(page.getContent().stream().anyMatch(result -> result.getId().equals(toBoundary.getId())));
    }

    @Test
    void returnsEmptyPageWhenNoCandidateMatches() {
        saveRequest("Existing", "Synthetic", "Candidate", LocalDate.of(2020, 2, 3));

        Page<BaptismRequest> page = baptismRequestRepository.listBaptismRequestByCriterioAndDate(
                "No Such Candidate", null, null, PageRequest.of(0, 20));

        assertNotNull(page);
        assertTrue(page.isEmpty());
        assertEquals(0, page.getTotalElements());
    }

    @Test
    void returnsPagedResultsOrderedByAppointment() {
        saveRequest("Paged", "Synthetic", "Later", LocalDate.of(2020, 3, 3));
        BaptismRequest earliest = saveRequest("Paged", "Synthetic", "Earlier", LocalDate.of(2020, 1, 1));
        saveRequest("Paged", "Synthetic", "Middle", LocalDate.of(2020, 2, 2));

        Page<BaptismRequest> firstPage = baptismRequestRepository.listBaptismRequestByCriterioAndDate(
                "Paged Synthetic", null, null, PageRequest.of(0, 2));
        Page<BaptismRequest> secondPage = baptismRequestRepository.listBaptismRequestByCriterioAndDate(
                "Paged Synthetic", null, null, PageRequest.of(1, 2));

        assertEquals(3, firstPage.getTotalElements());
        assertEquals(2, firstPage.getContent().size());
        assertEquals(1, secondPage.getContent().size());
        assertEquals(earliest.getId(), firstPage.getContent().get(0).getId());
        assertTrue(firstPage.getContent().get(0).getAppointment()
                .isBefore(firstPage.getContent().get(1).getAppointment()));
        assertTrue(firstPage.getContent().get(1).getAppointment()
                .isBefore(secondPage.getContent().get(0).getAppointment()));
    }

    private BaptismRequest saveRequest(String name, String surname1, String surname2, LocalDate appointment) {
        BaptismalCandidate candidate = new BaptismalCandidate();
        Person person = candidate.getPersonData();
        person.setName(name);
        person.setSurname1(surname1);
        person.setSurname2(surname2);
        person.setGender(GenderEnum.M);
        person.setBirthday(LocalDate.of(2000, 1, 1));
        candidate.setBirthLocation("Synthetic location");
        candidate.setActive(true);
        candidate = baptismalCandidateRepository.saveAndFlush(candidate);

        BaptismRequest request = new BaptismRequest(candidate);
        request.setAppointment(appointment);
        return baptismRequestRepository.saveAndFlush(request);
    }
}
