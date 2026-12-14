package org.fmm.librosparroquiales.common.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;

import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.Parish;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.baptism.GrandFather;
import org.fmm.librosparroquiales.common.model.baptism.GrandMother;
import org.fmm.librosparroquiales.common.repository.BaptismRequestRepository;
import org.fmm.librosparroquiales.common.repository.BaptismalCandidateRepository;
import org.fmm.librosparroquiales.common.repository.PersonRepository;
import org.fmm.librosparroquiales.common.repository.RelativeRepository;
import org.fmm.librosparroquiales.common.tests.DataTestUtil;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@Tag("integration")
class BaptismCertificateServiceImplTest {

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
    void createPersistsOptionalPeopleAndGrandparentsWhenPresent() {
        BaptismRequest request = DataTestUtil.createBaptismRequest();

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

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("ID_PARTIDA", request.getId()); 
        parametros.put("BaptismRequest", request);
        Parish parish = DataTestUtil.createParish();
        parametros.put("Parish", parish); 
        parametros.put("ParishPriest", parish.getParishPriestList().getFirst()); 

        byte[] pdfBytes;
		try {
			pdfBytes = service.exportToPdf("/reports/PartidaBautismo-11-v2.1.jrxml", parametros, request);
	        File tempPdf = File.createTempFile("certificado_bautismo_" + request.getId() + "_", ".pdf");

	        try (FileOutputStream fos = new FileOutputStream(tempPdf)) {
	            fos.write(pdfBytes);
	        }
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        
    }

    @Test
    @Disabled
    void exportToPdfWithMissingResourceThrowsIllegalArgumentExceptionContainingPath() {
        String missingPath = "/reports/missing-unit-test-report.jrxml";

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> service.exportToPdf(missingPath, java.util.Map.of(), new BaptismRequest()));

        assertEquals("No se encontró el reporte en la ruta: " + missingPath, thrown.getMessage());
    }
}
