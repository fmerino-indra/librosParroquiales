package org.fmm.librosparroquiales.common.tests;

import java.time.LocalDate;

import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.BaptismalCandidate;
import org.fmm.librosparroquiales.common.model.Parish;
import org.fmm.librosparroquiales.common.model.ParishPriest;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.baptism.Father;
import org.fmm.librosparroquiales.common.util.enums.GenderEnum;

public class DataTestUtil {

    public static BaptismalCandidate createMinorCandidate(String name, GenderEnum gender) {
        BaptismalCandidate candidate = new BaptismalCandidate();
        Person person = createPerson(name, gender, LocalDate.of(1980, 1, 1));
        candidate.setPersonData(person);
        person.setBirthday(LocalDate.of(2021, 3, 4));
        candidate.setBirthLocation("Synthetic location");
        candidate.setActive(true);
        return candidate;
    }

    public static BaptismalCandidate createAdultCandidate(String name, GenderEnum gender) {
        BaptismalCandidate candidate = new BaptismalCandidate();
        Person person = createPerson(name, gender, LocalDate.of(1980, 1, 1));
        candidate.setPersonData(person);
        person.setBirthday(LocalDate.of(1981, 1, 1));
        candidate.setBirthLocation("Synthetic location");
        candidate.setActive(true);
        return candidate;
    }

    public static Person createPerson(String name, GenderEnum gender, LocalDate birthday) {
        Person person = new Person();
        person.setName(String.format("%s",name));
        person.setSurname1("Synthetic");
        person.setSurname2("Test");
        person.setGender(gender);
        person.setBirthday(birthday);
        return person;
    }

    public static Address createAddress() {
    	Address address = new Address();
    	address.setCity("Synthetic city");
    	address.setProvince("Synthetic province");
    	address.setCountry("Synthetic country");

    	address.setStreetName("Synthetic Street");
    	address.setStreetNumber("Synthetic Number");
    	address.setPostalCode("01234");
    	address.setFloor("Synthetic Floor");
    	address.setDoor("Synthetic Door");
    	
    	return address;
    }
    
    public static String createBirthdayLocation() {
    	return String.format("%s (%s - %s)", "Madrid", "Madrid", "España");
    }
    public static Father createFather(String name) {
    	Father father = new Father();
    	Person personFather = createPerson(name, GenderEnum.M, LocalDate.of(1981, 1, 1));
    	father.setPersonData(personFather);
    	father.setBirthLocation(createBirthdayLocation());
    	father.setAddress(createAddress());
    	return father;
    }
    public static BaptismRequest createBaptismRequest() {
    	BaptismRequest baptismRequest = new BaptismRequest();
    	
        BaptismalCandidate candidate = createMinorCandidate("Synthetic Name", GenderEnum.M);

        Father father = createFather("Synthetic Name");
        baptismRequest.setCandidate(candidate);
        baptismRequest.setFather(father);
        baptismRequest.setAppointment(LocalDate.of(2021, 4, 5));
    	
    	return baptismRequest;
    }
    
    public static Parish createParish() {
    	Parish parish = new Parish();
        parish.setName("Synthetic Parish");
        parish.setAddress(createAddress());

        Person priestPerson = createPerson("Synthetic Priest", GenderEnum.M, null);
        priestPerson.setMarried(false);

        ParishPriest priest = new ParishPriest();
        priest.setPersonData(priestPerson);
        parish.addParishPriest(priest);
    	
    	return parish;
    }
}
