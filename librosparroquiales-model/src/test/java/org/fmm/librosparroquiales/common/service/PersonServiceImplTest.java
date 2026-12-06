package org.fmm.librosparroquiales.common.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.baptism.Father;
import org.fmm.librosparroquiales.common.model.baptism.GrandFather;
import org.fmm.librosparroquiales.common.model.baptism.GrandMother;
import org.fmm.librosparroquiales.common.model.baptism.Mother;
import org.fmm.librosparroquiales.common.repository.PersonRepository;
import org.fmm.librosparroquiales.common.repository.RelativeRepository;
import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class PersonServiceImplTest {

    @Mock
    private PersonRepository personRepository;
    @Mock
    private RelativeRepository relativeRepository;

    @InjectMocks
    private PersonServiceImpl service;

    @Test
    void findPersonDelegatesSearchTermsToRepository() {
        List<Person> expected = List.of(new Person());
        when(personRepository.findByNameContainingIgnoreCaseOrSurname1ContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                "Ana", "García", "López")).thenReturn(expected);

        assertSame(expected, service.findPerson("Ana", "García", "López"));
        verify(personRepository).findByNameContainingIgnoreCaseOrSurname1ContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                "Ana", "García", "López");
    }

    @Test
    void findPersonReturnsEmptyResultFromRepository() {
        List<Person> emptyResult = List.of();
        when(personRepository.findByNameContainingIgnoreCaseOrSurname1ContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                "Missing", "", "")).thenReturn(emptyResult);

        assertSame(emptyResult, service.findPerson("Missing", "", ""));
        verify(personRepository).findByNameContainingIgnoreCaseOrSurname1ContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                "Missing", "", "");
    }

    @Test
    void findPersonPassesNullAndEmptyCriteriaUnchanged() {
        List<Person> expected = List.of();
        when(personRepository.findByNameContainingIgnoreCaseOrSurname1ContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                null, "", null)).thenReturn(expected);

        assertSame(expected, service.findPerson(null, "", null));
        verify(personRepository).findByNameContainingIgnoreCaseOrSurname1ContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                null, "", null);
    }

    @Test
    void findPersonByGenderWithoutGenderUsesUnfilteredRepositoryQuery() {
        List<Person> expected = List.of(new Person());
        when(personRepository.findByNameContainingIgnoreCaseOrSurname1ContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                "Ana", "García", "López")).thenReturn(expected);

        assertSame(expected, service.findPersonByGender("Ana", "García", "López", null));
        verify(personRepository).findByNameContainingIgnoreCaseOrSurname1ContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                "Ana", "García", "López");
    }

    @Test
    void findPersonByGenderWithoutGenderReturnsEmptyRepositoryResult() {
        List<Person> emptyResult = List.of();
        when(personRepository.findByNameContainingIgnoreCaseOrSurname1ContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                "Nobody", "", "")).thenReturn(emptyResult);

        assertSame(emptyResult, service.findPersonByGender("Nobody", "", "", null));
        verify(personRepository).findByNameContainingIgnoreCaseOrSurname1ContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                "Nobody", "", "");
    }

    @Test
    void findPersonByGenderUsesGenderFilteredRepositoryQuery() {
        List<Person> expected = List.of(new Person());
        when(personRepository.findByNameContainingIgnoreCaseAndGenderOrSurname1ContainingIgnoreCaseAndGenderOrSurname2ContainingIgnoreCaseAndGender(
                "Ana", GenderEnum.F, "García", GenderEnum.F, "López", GenderEnum.F)).thenReturn(expected);

        assertSame(expected, service.findPersonByGender("Ana", "García", "López", GenderEnum.F));
        verify(personRepository).findByNameContainingIgnoreCaseAndGenderOrSurname1ContainingIgnoreCaseAndGenderOrSurname2ContainingIgnoreCaseAndGender(
                "Ana", GenderEnum.F, "García", GenderEnum.F, "López", GenderEnum.F);
    }

    @Test
    void findPersonByGenderUsesSameMaleGenderForEachSearchTerm() {
        List<Person> expected = List.of();
        when(personRepository.findByNameContainingIgnoreCaseAndGenderOrSurname1ContainingIgnoreCaseAndGenderOrSurname2ContainingIgnoreCaseAndGender(
                "Luis", GenderEnum.M, "García", GenderEnum.M, "Pérez", GenderEnum.M)).thenReturn(expected);

        assertSame(expected, service.findPersonByGender("Luis", "García", "Pérez", GenderEnum.M));
        verify(personRepository).findByNameContainingIgnoreCaseAndGenderOrSurname1ContainingIgnoreCaseAndGenderOrSurname2ContainingIgnoreCaseAndGender(
                "Luis", GenderEnum.M, "García", GenderEnum.M, "Pérez", GenderEnum.M);
    }

    @Test
    void findRelativeMethodsDelegateUsingPersonId() {
        Person person = new Person();
        person.setId(42);
        Optional<Father> father = Optional.of(new Father());
        Optional<Mother> mother = Optional.of(new Mother());
        Optional<GrandFather> grandFather = Optional.of(new GrandFather());
        Optional<GrandMother> grandMother = Optional.of(new GrandMother());
        when(relativeRepository.findFullFatherByPersonId(42)).thenReturn(father);
        when(relativeRepository.findFullMotherByPersonId(42)).thenReturn(mother);
        when(relativeRepository.findFullGrandFatherByPersonId(42)).thenReturn(grandFather);
        when(relativeRepository.findFullGrandMotherByPersonId(42)).thenReturn(grandMother);

        assertSame(father, service.findFatherByPerson(person));
        assertSame(mother, service.findMotherByPerson(person));
        assertSame(grandFather, service.findGrandFatherByPerson(person));
        assertSame(grandMother, service.findGrandMotherByPerson(person));

        verify(relativeRepository).findFullFatherByPersonId(42);
        verify(relativeRepository).findFullMotherByPersonId(42);
        verify(relativeRepository).findFullGrandFatherByPersonId(42);
        verify(relativeRepository).findFullGrandMotherByPersonId(42);
    }

    @Test
    void findRelativeMethodsReturnEmptyOptionalsWhenNoRelativeExists() {
        Person person = new Person();
        person.setId(73);
        Optional<Father> father = Optional.empty();
        Optional<Mother> mother = Optional.empty();
        Optional<GrandFather> grandFather = Optional.empty();
        Optional<GrandMother> grandMother = Optional.empty();
        when(relativeRepository.findFullFatherByPersonId(73)).thenReturn(father);
        when(relativeRepository.findFullMotherByPersonId(73)).thenReturn(mother);
        when(relativeRepository.findFullGrandFatherByPersonId(73)).thenReturn(grandFather);
        when(relativeRepository.findFullGrandMotherByPersonId(73)).thenReturn(grandMother);

        assertSame(father, service.findFatherByPerson(person));
        assertSame(mother, service.findMotherByPerson(person));
        assertSame(grandFather, service.findGrandFatherByPerson(person));
        assertSame(grandMother, service.findGrandMotherByPerson(person));

        verify(relativeRepository).findFullFatherByPersonId(73);
        verify(relativeRepository).findFullMotherByPersonId(73);
        verify(relativeRepository).findFullGrandFatherByPersonId(73);
        verify(relativeRepository).findFullGrandMotherByPersonId(73);
    }
}
