package org.fmm.librosparroquiales.common.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.BaptismalCandidate;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.baptism.Father;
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

        var fatherGrandFather = new org.fmm.librosparroquiales.common.model.baptism.GrandFather();
        fatherGrandFather.setPersonData(new Person());
        var fatherGrandMother = new org.fmm.librosparroquiales.common.model.baptism.GrandMother();
        fatherGrandMother.setPersonData(new Person());
        var motherGrandFather = new org.fmm.librosparroquiales.common.model.baptism.GrandFather();
        motherGrandFather.setPersonData(new Person());
        var motherGrandMother = new org.fmm.librosparroquiales.common.model.baptism.GrandMother();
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
    @SuppressWarnings("unchecked")
    void getBaptismRequestRequestsFirstPageOfTwentySortedByAppointmentDescending() {
        Page<BaptismRequest> expected = org.mockito.Mockito.mock(Page.class);
        when(baptismRequestRepository.listBaptismRequestByCriterioAndDate(
                org.mockito.ArgumentMatchers.eq("Ana"), org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(), any(Pageable.class))).thenReturn(expected);

        Page<BaptismRequest> result = service.getBaptismRequest("Ana", null, null);

        assertSame(expected, result);
        Pageable expectedPageable = PageRequest.of(0, 20, Sort.by("br.appointment").descending());
        verify(baptismRequestRepository).listBaptismRequestByCriterioAndDate(
                "Ana", null, null, expectedPageable);
    }
}
