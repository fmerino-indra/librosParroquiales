package org.fmm.librosparroquiales.common.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.Parish;
import org.fmm.librosparroquiales.common.model.ParishPriest;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.repository.BaptismRequestRepository;
import org.fmm.librosparroquiales.common.testconfig.LibrosParroquialesCommonTestApplication;
import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@SpringBootTest
@ContextConfiguration(classes = LibrosParroquialesCommonTestApplication.class)
@Tag("integration")
class LibrosParroquialesServicesTests {

    @Autowired
    private BaptismRequestService baptismRequestService;
    @Autowired
    private BaptismRequestRepository baptismRequestRepository;

    @Test
    public void testReport() throws Exception {
        BaptismRequest br = baptismRequestRepository.findBaptismById(3);
        byte[] pdf;
        Map<String, Object> parameters = new HashMap<>();
        List<BaptismRequest> dataSourceElement = Collections.singletonList(br);
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(dataSourceElement);
        Parish parish = createSampleParish();
        parameters.put("Parish", parish);
        parameters.put("ParishPriest", parish.getParishPriestActive());
        parameters.put("BaptismRequest", br);
        pdf = baptismRequestService.exportToPdf("/reports/PartidaBautismo-11-v2.1.jrxml", parameters, br);
        savePdf(pdf, "./fichero-text.pdf");
    }

    public void savePdf(byte[] pdfBytes, String filePath) throws IOException {
        Path path = Paths.get(filePath);
        Files.createDirectories(path.getParent());
        Files.write(path, pdfBytes);
    }

    private Parish createSampleParish() {
        Parish parish = new Parish();
        parish.setName("San Pedro Regalado y San José de Calasanz");
        parish.setNif("0123456789F");
        parish.setTfno("917862230");
        ParishPriest parishPriest = new ParishPriest();
        parishPriest.setInitDate(LocalDate.of(2024, 9, 1));
        Person person = new Person();
        person.setGender(GenderEnum.M);
        person.setName("Edgar Pablo");
        person.setSurname1("Mena");
        person.setSurname2("Alcázar");
        Address address = new Address();
        address.setStreetName("Plaza Peña Gudina");
        address.setStreetNumber("1");
        address.setPostalCode("28018");
        address.setCity("Madrid");
        address.setProvince("Madrid");
        address.setCountry("España");
        parish.setAddress(address);
        parishPriest.setPersonData(person);
        parish.addParishPriest(parishPriest);
        return parish;
    }
}
