package org.fmm.librosparroquiales.common.service;

import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.common.repository.AddressRepository;
import org.fmm.librosparroquiales.common.testconfig.LibrosParroquialesCommonEntityTestConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ContextConfiguration(classes = LibrosParroquialesCommonEntityTestConfiguration.class)

@Import(AddressServiceImpl.class) // Importa tu implementación real del servicio
@Tag("unit")
class AddressServiceCriteriaTest {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private AddressService addressService;

    @BeforeEach
    void setUp() {
        addressRepository.deleteAll();

        addressRepository.save(createAddress("Calle Alcalá", "120", "2º", "B", "28009", "Madrid", "Madrid", "España"));
        addressRepository.save(createAddress("Avenida Constitución", "45", "1º", "A", "41001", "Sevilla", "Sevilla", "España"));
        addressRepository.save(createAddress("Plaza Mayor", "1", null, null, "37002", "Salamanca", "Salamanca", "España"));
    }

    @Test
    @DisplayName("Debe encontrar direcciones combinando calle, número y población sin tildes ni orden fijo")
    void findByCriteria_tokensAndAccents() {
        // Tu puta madre
        // Buscamos sin tildes y mezclando población + calle + número
        List<Address> result = addressService.findAddressByCriteria("madrid alcala 120");

        assertEquals(1, result.size());
        assertEquals("Calle Alcalá", result.get(0).getStreetName());
        assertEquals("120", result.get(0).getStreetNumber());
        assertEquals("Madrid", result.get(0).getCity());
    }

    @Test
    @DisplayName("Debe encontrar direcciones filtrando por código postal")
    void findByCriteria_byPostalCode() {
        List<Address> result = addressService.findAddressByCriteria("41001");

        assertEquals(1, result.size());
        assertEquals("Avenida Constitución", result.get(0).getStreetName());
        assertEquals("Sevilla", result.get(0).getCity());
    }

    @Test
    @DisplayName("Debe devolver todas las direcciones ordenadas por ciudad y calle si el filtro está vacío")
    void findByCriteria_blankReturnsAllOrdered() {
        List<Address> result = addressService.findAddressByCriteria("   ");

        assertEquals(3, result.size());
        // Orden esperado por city ascendente: Madrid, Salamanca, Sevilla
        assertEquals("Madrid", result.get(0).getCity());
        assertEquals("Salamanca", result.get(1).getCity());
        assertEquals("Sevilla", result.get(2).getCity());
    }

    @Test
    @DisplayName("No debe devolver resultados si una de las palabras no coincide")
    void findByCriteria_noMatchWhenOneTokenFails() {
        List<Address> result = addressService.findAddressByCriteria("Alcalá Sevilla");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Debe persistir una nueva dirección y asignarle un ID")
    void save_persistsNewAddress() {
        Address nueva = createAddress("Calle Gran Vía", "32", "4º", "Izq", "28013", "Madrid", "Madrid", "España");

        Address guardada = addressService.save(nueva);

        assertNotNull(guardada.getId());
        assertEquals(4, addressRepository.count());
    }

    private Address createAddress(
            String streetName,
            String streetNumber,
            String floor,
            String door,
            String postalCode,
            String city,
            String province,
            String country) {
        Address address = new Address();
        address.setStreetName(streetName);
        address.setStreetNumber(streetNumber);
        address.setFloor(floor);
        address.setDoor(door);
        address.setPostalCode(postalCode);
        address.setCity(city);
        address.setProvince(province);
        address.setCountry(country);
        return address;
    }
}
