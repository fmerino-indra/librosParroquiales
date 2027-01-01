package org.fmm.librosparroquiales.common.service;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class AbstractServiceImpl {
    /**
     * Realiza sentencias como esta:
     * sql
     * WHERE gender = 'M'
     * AND (name LIKE '%juan%' OR surname1 LIKE '%juan%' OR surname2 LIKE '%juan%')
     * AND (name LIKE '%pérez%' OR surname1 LIKE '%pérez%' OR surname2 LIKE '%pérez%')
     *
     * @param cb
     * @param field
     * @return
     */
    // Quita tildes en SQL (H2 / PostgreSQL / Oracle)
    protected Expression<String> normalize(CriteriaBuilder cb, Expression<String> field) {
        return cb.function(
                "TRANSLATE",
                String.class,
                cb.lower(field),
                cb.literal("áéíóúäëïöüâêîôûàèìòùñ"),
                cb.literal("aeiouaeiouaeiouaeioun")
        );
    }

    // Quita tildes en el texto introducido por el usuario en Java
    protected String stripAccent(String input) {
        return Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    protected <T> List<Predicate> generateOrCriteria(List<String> fields, Root<T> root, String rawCriteria, CriteriaBuilder cb) {
        /**
         WHERE gender = 'M'
         AND (name LIKE '%juan%' OR surname1 LIKE '%juan%' OR surname2 LIKE '%juan%')
         AND (name LIKE '%pérez%' OR surname1 LIKE '%pérez%' OR surname2 LIKE '%pérez%')
         */
        List<Predicate> predicates = new ArrayList<>();
        if (rawCriteria != null && !rawCriteria.isBlank()) {
            // Normalizamos también lo que escribe el usuario en Java (quita tildes y pasa a minúsculas)
            String cleanInput = stripAccent(rawCriteria.trim().toLowerCase());
            String[] tokens = cleanInput.split("\\s+");
            List<Predicate> predicatesAux = null;
            Predicate predicateAux = null;
            for (String token: tokens) {

                String pattern = String.format("%s%s%s", "%", token, "%");
                predicatesAux = new ArrayList<>();
                for (String field: fields) {
                    predicateAux = cb.like(normalize(cb, root.get(field)), pattern);
                    predicatesAux.add(predicateAux);
                }
                Predicate matchesAnyField = cb.or(predicatesAux.toArray(new Predicate[0]));
                predicates.add(matchesAnyField);
            }
        }
        return predicates;
    }
}
