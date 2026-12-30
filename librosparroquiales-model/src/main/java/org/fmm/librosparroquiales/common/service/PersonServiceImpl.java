package org.fmm.librosparroquiales.common.service;

import java.text.Normalizer;
import java.util.ArrayList;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;

@Service(value = "PersonService")
public class PersonServiceImpl implements PersonService {

	@Autowired
	private PersonRepository personRepository;
	
	@Autowired
	private RelativeRepository relativeRepository;
	
	@Override
	public List<Person> findPerson(String name, String surname1, String surname2) {
		return personRepository.findByNameContainingIgnoreCaseOrSurname1ContainingIgnoreCaseOrSurname2ContainingIgnoreCase(name, surname1, surname2);
	}

	@Override
	public List<Person> findPersonByGender(String name, String surname1, String surname2, GenderEnum gender) {
		if (gender == null)
			return personRepository.findByNameContainingIgnoreCaseOrSurname1ContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
					name, surname1, surname2);
		return personRepository.findByNameContainingIgnoreCaseAndGenderOrSurname1ContainingIgnoreCaseAndGenderOrSurname2ContainingIgnoreCaseAndGender(
				name, gender,
				surname1, gender,
				surname2, gender);
	}

	@Override
	public Optional<Father> findFatherByPerson(Person person) {
		Optional<Father> optFather = null;
		optFather = relativeRepository.findFullFatherByPersonId(person.getId());
		return optFather;
	}

	@Override
	public Optional<Mother> findMotherByPerson(Person person) {
		Optional<Mother> optMother = null;
		optMother = relativeRepository.findFullMotherByPersonId(person.getId());
		return optMother;
	}

	@Override
	public Optional<GrandFather> findGrandFatherByPerson(Person person) {
		Optional<GrandFather> optGrandFather = null;
		optGrandFather = relativeRepository.findFullGrandFatherByPersonId(person.getId());
		return optGrandFather;
	}

	@Override
	public Optional<GrandMother> findGrandMotherByPerson(Person person) {
		Optional<GrandMother> optGrandMother = null;
		optGrandMother = relativeRepository.findFullGrandMotherByPersonId(person.getId());
		return optGrandMother;
	}


	@Override
	public List<Person> findPersonByCriteria(String rawCriteria, GenderEnum gender) {
		return personRepository.findAll( (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			
			// Filtro estricto por sexo (si aplica al rol, ej. Padre/Madre)
			if (gender != null) {
				predicates.add(cb.equal(root.get("gender"), gender));
			}
			if (rawCriteria != null && !rawCriteria.isBlank()) {
				// Normalizamos también lo que escribe el usuario en Java (quita tildes y pasa a minúsculas)
				String cleanInput = stripAccent(rawCriteria.trim().toLowerCase());
				String[] tokens = cleanInput.split("\\s+");
				for (String token: tokens) {
					String pattern = String.format("%s%s%s", "%", token, "%");
					Predicate matchesAnyField = cb.or(
						cb.like(normalize(cb, root.get("name")), pattern),
						cb.like(normalize(cb, root.get("surname1")), pattern),
						cb.like(normalize(cb, root.get("surname2")), pattern)
					);
					predicates.add(matchesAnyField);
				}
			}
			
			query.orderBy(
				cb.asc(root.get("surname1")),
				cb.asc(root.get("surname2")),
				cb.asc(root.get("name"))
			);
			
			return cb.and( predicates.toArray(new Predicate[0]) );
		});
	}

	/**
	 * Realiza sentencias como esta:
	 * sql
			WHERE gender = 'M'
			  AND (name LIKE '%juan%' OR surname1 LIKE '%juan%' OR surname2 LIKE '%juan%')
			  AND (name LIKE '%pérez%' OR surname1 LIKE '%pérez%' OR surname2 LIKE '%pérez%')
	 * @param cb
	 * @param field
	 * @return
	 */
	// Quita tildes en SQL (H2 / PostgreSQL / Oracle)
	private Expression<String> normalize(CriteriaBuilder cb, Expression<String> field) {
		return cb.function(
			"TRANSLATE", 
			String.class,
			cb.lower(field),
			cb.literal("áéíóúäëïöüâêîôûàèìòùñ"),
			cb.literal("aeiouaeiouaeiouaeioun")
		);
	}
	
	// Quita tildes en el texto introducido por el usuario en Java
	private String stripAccent(String input) {
		return Normalizer.normalize(input, Normalizer.Form.NFD)
			.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
	}
}
