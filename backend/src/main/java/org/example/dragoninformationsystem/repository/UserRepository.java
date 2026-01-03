package org.example.dragoninformationsystem.repository;

import jakarta.annotation.PostConstruct;
import org.example.dragoninformationsystem.model.entity.User;

import java.util.Optional;

public class UserRepository extends BaseRepository<User, Long> {

    @PostConstruct
    public void init() {
        setEntityClass(User.class);
    }

    public Optional<User> findByName(String username) {
        System.out.println(username);
        String jpql = "SELECT u FROM User u WHERE u.name = :username";
        return entityManager.createQuery(jpql, User.class)
                .setParameter("username", username)
                .getResultList()
                .stream()
                .findFirst();
    }
}
