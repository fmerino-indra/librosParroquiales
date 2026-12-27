package org.fmm.librosparroquiales.common.service;

import java.awt.GraphicsEnvironment;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.BaptismalCandidate;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.Relative;
import org.fmm.librosparroquiales.common.model.baptism.Father;
import org.fmm.librosparroquiales.common.model.baptism.GrandFather;
import org.fmm.librosparroquiales.common.model.baptism.GrandMother;
import org.fmm.librosparroquiales.common.model.baptism.Mother;
import org.fmm.librosparroquiales.common.repository.AddressRepository;
import org.fmm.librosparroquiales.common.repository.BaptismRequestRepository;
import org.fmm.librosparroquiales.common.repository.BaptismalCandidateRepository;
import org.fmm.librosparroquiales.common.repository.PersonRepository;
import org.fmm.librosparroquiales.common.repository.RelativeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service(value = "BaptismRequestService")
public class BaptismRequestServiceImpl implements BaptismRequestService {

    @Autowired
    private BaptismRequestRepository baptismRequestRepository;
    @Autowired
    private BaptismalCandidateRepository baptismalCandidateRepository;
    @Autowired
    private RelativeRepository relativeRepository;
    @Autowired
    private PersonRepository personRepository;
    @Autowired
    private AddressRepository addressRepository;

    @Override
    public Page<BaptismRequest> getBaptismRequest(String criterio, LocalDate from, LocalDate to) {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("br.appointment").descending());
        Page<BaptismRequest> result = null;
        result = baptismRequestRepository.listBaptismRequestByCriterioAndDate(criterio, from, to, pageable);
        return result;
    }

    @Override
    public BaptismRequest baptismRequestCreate(BaptismRequest baptismRequest) {
        validateRelativePersonData(baptismRequest.getFather(), "father");
        validateRelativePersonData(baptismRequest.getMother(), "mother");
        validateRelativePersonData(baptismRequest.getFatherGrandFather(), "fatherGrandFather");
        validateRelativePersonData(baptismRequest.getFatherGrandMother(), "fatherGrandMother");
        validateRelativePersonData(baptismRequest.getMotherGrandFather(), "motherGrandFather");
        validateRelativePersonData(baptismRequest.getMotherGrandMother(), "motherGrandMother");

        BaptismalCandidate candidate = baptismRequest.getCandidate();
        Father father = baptismRequest.getFather();
        Mother mother = baptismRequest.getMother();
        GrandFather fatherGrandFather = baptismRequest.getFatherGrandFather();
        GrandMother fatherGrandMother = baptismRequest.getFatherGrandMother();
        GrandFather motherGrandFather = baptismRequest.getMotherGrandFather();
        GrandMother motherGrandMother = baptismRequest.getMotherGrandMother();
        Person godfather = baptismRequest.getGodFather();
        Person godmother = baptismRequest.getGodMother();
        Person celebrant = baptismRequest.getMinister();
        
        Person aux = null;
        
        candidate = baptismalCandidateRepository.save(candidate);

        
        
        if (father != null) {
            Integer personId = father.getPersonData().getId();
            Address address = father.getAddress();
            if (address != null) {
            	address = addressRepository.save(address);
            	father.setAddress(address);
            }
            if (personId != null) {
                Optional<Person> existingPerson = personRepository.findById(personId);
                existingPerson.ifPresent(father::setPersonData);
            } else {
            	aux = personRepository.save(father.getPersonData());
            }
            relativeRepository.save(father);
        }
        if (mother != null) {
        	mother = (Mother)saveRelativePersonDataPersonId(mother);
        	/*
        	Integer personId = mother.getPersonData().getId();
        	if (personId != null) {
        		Optional<Person> existingPerson = personRepository.findById(personId);
        		existingPerson.ifPresent(mother::setPersonData);
        	} else {
        		aux = personRepository.save(mother.getPersonData());
        		mother.setPersonData(aux);
        	}
            relativeRepository.save(mother);
            */
        }
        if (fatherGrandFather != null) {
        	fatherGrandFather = (GrandFather)saveRelativePersonDataPersonId(fatherGrandFather);

//            fatherGrandFather.setPersonData(personRepository.save(fatherGrandFather.getPersonData()));
//            relativeRepository.save(fatherGrandFather);
        }
        if (fatherGrandMother != null) {
        	fatherGrandMother = (GrandMother)saveRelativePersonDataPersonId(fatherGrandMother);

//            fatherGrandMother.setPersonData(personRepository.save(fatherGrandMother.getPersonData()));
//            relativeRepository.save(fatherGrandMother);
        }
        if (motherGrandFather != null) {
        	motherGrandFather = (GrandFather)saveRelativePersonDataPersonId(motherGrandFather);
        	
//            motherGrandFather.setPersonData(personRepository.save(motherGrandFather.getPersonData()));
//            relativeRepository.save(motherGrandFather);
        }
        if (motherGrandMother != null) {
        	motherGrandMother = (GrandMother)saveRelativePersonDataPersonId(motherGrandMother);

//            motherGrandMother.setPersonData(personRepository.save(motherGrandMother.getPersonData()));
//            relativeRepository.save(motherGrandMother);
        }
        if (godfather != null) {
            godfather = personRepository.save(godfather);
        }
        if (godmother != null) {
            godmother = personRepository.save(godmother);
        }
        if (celebrant != null) {
            celebrant = personRepository.save(celebrant);
        }

        baptismRequest.setGodFather(godfather);
        baptismRequest.setGodMother(godmother);
        baptismRequest.setMinister(celebrant);
        baptismRequestRepository.save(baptismRequest);

        return baptismRequest;
    }

    private Relative saveRelativePersonDataPersonId(Relative relative) {
        Person aux = null;
    	
    	Integer personId = relative.getPersonData().getId();
        Address address = relative.getAddress();
        if (address != null) {
        	address = addressRepository.save(address);
        	relative.setAddress(address);
        }
    	
    	if (personId != null) {
    		Optional<Person> existingPerson = personRepository.findById(personId);
    		existingPerson.ifPresent(relative::setPersonData);
    	} else {
    		aux = personRepository.save(relative.getPersonData());
    		relative.setPersonData(aux);
    	}
        return relativeRepository.save(relative);
    }
    
    private void validateRelativePersonData(Relative relative, String relationName) {
        if (relative != null && relative.getPersonData() == null) {
            throw new IllegalArgumentException("The " + relationName + " must have person data");
        }
    }

    @Override
    public byte[] exportToPdf(String reportPath, Map<String, Object> params, BaptismRequest baptism) throws Exception {
        InputStream reportStream = getClass().getResourceAsStream(reportPath);
        if (reportStream == null) {
            throw new IllegalArgumentException("No se encontró el reporte en la ruta: " + reportPath);
        }

        System.out.println(JasperCompileManager.class.getProtectionDomain().getCodeSource().getLocation());
        System.out.println(getClass().getResource("/imgs/logo-san-pedro-original.png"));
        System.out.println(getClass().getResource("imgs/logo-san-pedro-original.png"));
        System.out.println(getClass().getClassLoader().getResource("jasperreports_extension.properties"));
        System.out.println(baptism.getCandidate().getBirthday().format(DateTimeFormatter.ofPattern("dd")) + "/"
                + baptism.getCandidate().getBirthday().format(DateTimeFormatter.ofPattern("MMMM")) + "/"
                + baptism.getCandidate().getBirthday().format(DateTimeFormatter.ofPattern("yyyy")));

        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Arrays.stream(ge.getAvailableFontFamilyNames()).filter(f -> f.contains("Roman")).forEach(System.out::println);

        JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
        List<BaptismRequest> baptismList = new ArrayList<>();
        baptismList.add(baptism);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params,
                new JRBeanCollectionDataSource(baptismList));
        return JasperExportManager.exportReportToPdf(jasperPrint);
    }

	@Override
	public byte[] exportToPdf(Map<String, Object> params, BaptismRequest baptism) throws Exception {
		// TODO Auto-generated method stub
		return exportToPdf("/reports/PartidaBautismo-11-v2.1.jrxml", params, baptism);
	}
}
