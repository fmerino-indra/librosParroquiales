package org.fmm.librosparroquiales.common.service;

import jakarta.persistence.criteria.Predicate;
import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.common.repository.AddressRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AddressServiceImpl extends AbstractServiceImpl implements AddressService {
    private final AddressRepository addressRepository;

    public AddressServiceImpl(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    @Override
    public List<Address> findAddressByCriteria(String rawCriteria) {
        return addressRepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.addAll(generateOrCriteria(List.of("streetName", "streetNumber","postalCode","city","province"),
                    root, rawCriteria, cb)
            );
            /*
            if (rawCriteria != null && !rawCriteria.isBlank()) {
                String cleanInput = stripAccent(rawCriteria.trim().toLowerCase());
                String[] tokens = cleanInput.split("\\s+");

                for (String token : tokens) {
                    String pattern = "%" + token + "%";
                    Predicate matchesAnyField = cb.or(
                            cb.like(normalize(cb, root.get("streetName")), pattern),
                            cb.like(normalize(cb, root.get("streetNumber")), pattern),
                            cb.like(normalize(cb, root.get("postalCode")), pattern),
                            cb.like(normalize(cb, root.get("city")), pattern),
                            cb.like(normalize(cb, root.get("province")), pattern)
                    );
                    predicates.add(matchesAnyField);
                }
            }
*/
            query.orderBy(
                    cb.asc(root.get("city")),
                    cb.asc(root.get("streetName")),
                    cb.asc(root.get("streetNumber"))
            );

            return cb.and(predicates.toArray(new Predicate[0]));
        });
    }

    @Override
    @Transactional
    public Address save(Address address) {
        return addressRepository.save(address);
    }
}
