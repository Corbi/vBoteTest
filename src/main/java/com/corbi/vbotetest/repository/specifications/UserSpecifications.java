package com.corbi.vbotetest.repository.specifications;

import com.corbi.vbotetest.model.User;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecifications {

    public static Specification<User> hasRole(String role) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("role"), role);
    }

    public static Specification<User> isBlocked(Boolean isBlocked) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("bloqued"), isBlocked);
    }
}
