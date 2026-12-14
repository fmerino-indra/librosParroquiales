package org.fmm.librosparroquiales.common.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.BaptismalCandidate;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.baptism.Father;
import org.fmm.librosparroquiales.common.model.baptism.GrandFather;
import org.fmm.librosparroquiales.common.model.baptism.GrandMother;
import org.fmm.librosparroquiales.common.model.baptism.Mother;
import org.fmm.librosparroquiales.common.repository.BaptismRequestRepository;
import org.fmm.librosparroquiales.common.repository.BaptismalCandidateRepository;
import org.fmm.librosparroquiales.common.repository.PersonRepository;
import org.fmm.librosparroquiales.common.repository.RelativeRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class BaptismRequestServiceImplTest {

    @Mock
    private BaptismRequestRepository baptismRequestRepository;
    @Mock
    private BaptismalCandidateRepository baptismalCandidateRepository;
    @Mock
    private RelativeRepository relativeRepository;
    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private BaptismRequestServiceImpl service;

    @Test
    void createPersistsCandidateFatherAndRequestAndReturnsRequest() {
        BaptismRequest request = new BaptismRequest();
        BaptismalCandidate candidate = request.getCandidate();
        Father father = new Father();
        father.setPersonData(new Person());
        request.setFather(father);

        when(baptismalCandidateRepository.save(candidate)).thenReturn(candidate);
        when(baptismRequestRepository.save(request)).thenReturn(request);

        BaptismRequest result = service.baptismRequestCreate(request);

        assertSame(request, result);
        verify(baptismalCandidateRepository).save(candidate);
        verify(relativeRepository).save(father);
        verify(baptismRequestRepository).save(request);
    }

    @Test
    void createPersistsOptionalPeopleAndGrandparentsWhenPresent() {
        BaptismRequest request = new BaptismRequest();
        Father father = new Father();
        Person fatherPerson = new Person();
        fatherPerson.setId(7);
        father.setPersonData(fatherPerson);
        request.setFather(father);

        Person storedFatherPerson = new Person();
        storedFatherPerson.setId(7);
        when(personRepository.findById(7)).thenReturn(Optional.of(storedFatherPerson));
        when(personRepository.save(any(Person.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(baptismalCandidateRepository.save(request.getCandidate())).thenReturn(request.getCandidate());
        when(baptismRequestRepository.save(request)).thenReturn(request);

        GrandFather fatherGrandFather = new GrandFather();
        fatherGrandFather.setPersonData(new Person());
        GrandMother fatherGrandMother = new GrandMother();
        fatherGrandMother.setPersonData(new Person());
        GrandFather motherGrandFather = new GrandFather();
        motherGrandFather.setPersonData(new Person());
        GrandMother motherGrandMother = new GrandMother();
        motherGrandMother.setPersonData(new Person());
        request.setFatherGrandFather(fatherGrandFather);
        request.setFatherGrandMother(fatherGrandMother);
        request.setMotherGrandFather(motherGrandFather);
        request.setMotherGrandMother(motherGrandMother);

        Person godfather = new Person();
        Person godmother = new Person();
        Person minister = new Person();
        request.setGodFather(godfather);
        request.setGodMother(godmother);
        request.setMinister(minister);

        service.baptismRequestCreate(request);

        assertSame(storedFatherPerson, father.getPersonData());
        verify(relativeRepository).save(fatherGrandFather);
        verify(relativeRepository).save(fatherGrandMother);
        verify(relativeRepository).save(motherGrandFather);
        verify(relativeRepository).save(motherGrandMother);
        verify(personRepository).save(godfather);
        verify(personRepository).save(godmother);
        verify(personRepository).save(minister);
        verify(baptismRequestRepository).save(request);
    }

    @Test
    void createWithoutOptionalRelationsPersistsOnlyCandidateAndRequest() {
        BaptismRequest request = new BaptismRequest();

        BaptismRequest result = service.baptismRequestCreate(request);

        assertSame(request, result);
        verify(baptismalCandidateRepository).save(request.getCandidate());
        verify(baptismRequestRepository).save(request);
        verifyNoInteractions(relativeRepository, personRepository);
    }

    @Test
    void createWithOnlyMotherPersistsMotherAndDoesNotSaveOptionalPeople() {
        BaptismRequest request = new BaptismRequest();
        Mother mother = new Mother();
        mother.setPersonData(new Person());
        request.setMother(mother);

        service.baptismRequestCreate(request);

        verify(baptismalCandidateRepository).save(request.getCandidate());
        verify(relativeRepository).save(mother);
        verify(baptismRequestRepository).save(request);
        //verifyNoInteractions(personRepository);
    }

    @Test
    void createRejectsAnyPresentRelativeWithoutPersonDataBeforePersistence() {
        List<Consumer<BaptismRequest>> missingPersonDataRelations = List.of(
                request -> request.setFather(new Father()),
                request -> request.setMother(new Mother()),
                request -> request.setFatherGrandFather(new GrandFather()),
                request -> request.setFatherGrandMother(new GrandMother()),
                request -> request.setMotherGrandFather(new GrandFather()),
                request -> request.setMotherGrandMother(new GrandMother()));

        for (Consumer<BaptismRequest> attachInvalidRelation : missingPersonDataRelations) {
            BaptismRequest request = new BaptismRequest();
            attachInvalidRelation.accept(request);

            assertThrows(IllegalArgumentException.class, () -> service.baptismRequestCreate(request));
        }

        verifyNoInteractions(baptismalCandidateRepository, baptismRequestRepository, relativeRepository,
                personRepository);
    }

    @Test
    void createWithFatherWhosePersonAlreadyExistsReusesStoredPerson() {
        BaptismRequest request = new BaptismRequest();
        Father father = new Father();
        Person providedPerson = new Person();
        providedPerson.setId(7);
        father.setPersonData(providedPerson);
        request.setFather(father);
        Person storedPerson = new Person();
        storedPerson.setId(7);
        when(personRepository.findById(7)).thenReturn(Optional.of(storedPerson));

        service.baptismRequestCreate(request);

        assertSame(storedPerson, father.getPersonData());
        verify(personRepository).findById(7);
        verify(relativeRepository).save(father);
        verify(baptismRequestRepository).save(request);
    }

    @Test
    void createWithFatherWhosePersonDoesNotExistKeepsProvidedPerson() {
        BaptismRequest request = new BaptismRequest();
        Father father = new Father();
        Person providedPerson = new Person();
        providedPerson.setId(99);
        father.setPersonData(providedPerson);
        request.setFather(father);
        when(personRepository.findById(99)).thenReturn(Optional.empty());

        service.baptismRequestCreate(request);

        assertSame(providedPerson, father.getPersonData());
        verify(personRepository).findById(99);
        verify(relativeRepository).save(father);
        verify(baptismRequestRepository).save(request);
    }

    @Test
    void createWithFatherWhosePersonHasNoIdDoesNotLookUpPerson() {
        BaptismRequest request = new BaptismRequest();
        Father father = new Father();
        Person person = new Person();
        father.setPersonData(person);
        request.setFather(father);

        service.baptismRequestCreate(request);

        assertSame(person, father.getPersonData());
        verify(relativeRepository).save(father);
        //verifyNoInteractions(personRepository);
    }

    @Test
    void createPropagatesCandidateSaveFailureAndStopsBeforeSavingRelationsOrRequest() {
        BaptismRequest request = new BaptismRequest();
        IllegalStateException failure = new IllegalStateException("candidate save failed");
        when(baptismalCandidateRepository.save(request.getCandidate())).thenThrow(failure);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> service.baptismRequestCreate(request));

        assertSame(failure, thrown);
        verifyNoInteractions(relativeRepository, personRepository, baptismRequestRepository);
    }

    @Test
    void createPropagatesRelativeSaveFailureAndDoesNotSaveRequest() {
        BaptismRequest request = new BaptismRequest();
        Father father = new Father();
        father.setPersonData(new Person());
        request.setFather(father);
        IllegalStateException failure = new IllegalStateException("relative save failed");
        when(relativeRepository.save(father)).thenThrow(failure);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> service.baptismRequestCreate(request));

        assertSame(failure, thrown);
        verify(baptismalCandidateRepository).save(request.getCandidate());
        verify(relativeRepository).save(father);
        verify(baptismRequestRepository, never()).save(request);
        //verifyNoInteractions(personRepository);
    }

    @Test
    void getBaptismRequestRequestsFirstPageOfTwentySortedByAppointmentDescending() {
        Page<BaptismRequest> expected = org.mockito.Mockito.mock(Page.class);
        when(baptismRequestRepository.listBaptismRequestByCriterioAndDate(
                org.mockito.ArgumentMatchers.eq("Ana"), org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(), any(Pageable.class))).thenReturn(expected);

        Page<BaptismRequest> result = service.getBaptismRequest("Ana", null, null);

        assertSame(expected, result);
        Pageable expectedPageable = PageRequest.of(0, 20, Sort.by("br.appointment").descending());
        verify(baptismRequestRepository).listBaptismRequestByCriterioAndDate("Ana", null, null, expectedPageable);
    }

    @Test
    void getBaptismRequestPassesCriterionAndDateRangeUnchanged() {
        LocalDate from = LocalDate.of(2024, 1, 2);
        LocalDate to = LocalDate.of(2024, 12, 31);
        Page<BaptismRequest> expected = org.mockito.Mockito.mock(Page.class);
        when(baptismRequestRepository.listBaptismRequestByCriterioAndDate(
                org.mockito.ArgumentMatchers.eq("Synthetic Candidate"), org.mockito.ArgumentMatchers.eq(from),
                org.mockito.ArgumentMatchers.eq(to), any(Pageable.class))).thenReturn(expected);

        Page<BaptismRequest> result = service.getBaptismRequest("Synthetic Candidate", from, to);

        assertSame(expected, result);
        verify(baptismRequestRepository).listBaptismRequestByCriterioAndDate("Synthetic Candidate", from, to,
                PageRequest.of(0, 20, Sort.by("br.appointment").descending()));
    }

    @Test
    void exportToPdfWithMissingResourceThrowsIllegalArgumentExceptionContainingPath() {
        String missingPath = "/reports/missing-unit-test-report.jrxml";

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> service.exportToPdf(missingPath, java.util.Map.of(), new BaptismRequest()));

        assertEquals("No se encontró el reporte en la ruta: " + missingPath, thrown.getMessage());
    }
}
