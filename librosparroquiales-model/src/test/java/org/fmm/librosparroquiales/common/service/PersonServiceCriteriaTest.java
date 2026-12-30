package org.fmm.librosparroquiales.common.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.repository.PersonRepository;
import org.fmm.librosparroquiales.common.testconfig.LibrosParroquialesCommonEntityTestConfiguration;
import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = LibrosParroquialesCommonEntityTestConfiguration.class)

@Import(PersonServiceImpl.class) // Importa tu implementación real del servicio
class PersonServiceCriteriaTest {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private PersonService personService;

    @BeforeEach
    void setUp() {
        personRepository.deleteAll();

        personRepository.save(createPerson("José María", "García", "López", GenderEnum.M));
        personRepository.save(createPerson("María José", "Pérez", "Nuñez", GenderEnum.F));
        personRepository.save(createPerson("Juan", "Fernández", "Gómez", GenderEnum.M));
    }

    @Test
    @DisplayName("Debe encontrar personas ignorando tildes, mayúsculas y orden de palabras")
    void findByCriteria_tokensAndAccents() {
        // Búsqueda sin tildes y en orden invertido (Apellido + Nombre)
        List<Person> result = personService.findPersonByCriteria("garcia jose", null);

        assertEquals(1, result.size());
        assertEquals("José María", result.get(0).getName());
        assertEquals("García", result.get(0).getSurname1());
    }

    @Test
    @DisplayName("Debe filtrar estrictamente por sexo cuando se indica GenderEnum")
    void findByCriteria_withGenderFilter() {
        // Tanto "José María" (M) como "María José" (F) contienen "jose", pero filtramos solo mujeres
        List<Person> result = personService.findPersonByCriteria("jose", GenderEnum.F);

        assertEquals(1, result.size());
        assertEquals("María José", result.get(0).getName());
        assertEquals(GenderEnum.F, result.get(0).getGender());
    }

    @Test
    @DisplayName("Debe devolver todos los registros ordenados si el criterio está vacío")
    void findByCriteria_blankReturnsAllOrdered() {
        List<Person> result = personService.findPersonByCriteria("   ", null);

        assertEquals(3, result.size());
        // Orden esperado por surname1 ascendente: Fernández, García, Pérez
        assertEquals("Fernández", result.get(0).getSurname1());
        assertEquals("García", result.get(1).getSurname1());
        assertEquals("Pérez", result.get(2).getSurname1());
    }

    @Test
    @DisplayName("No debe devolver resultados si una de las palabras no coincide")
    void findByCriteria_noMatchWhenOneTokenFails() {
        List<Person> result = personService.findPersonByCriteria("José Sánchez", null);

        assertTrue(result.isEmpty());
    }

    private Person createPerson(String name, String surname1, String surname2, GenderEnum gender) {
        Person p = new Person();
        p.setName(name);
        p.setSurname1(surname1);
        p.setSurname2(surname2);
        p.setGender(gender);
        p.setBirthday(LocalDate.of(1990, 5, 15));
        return p;
    }
}
