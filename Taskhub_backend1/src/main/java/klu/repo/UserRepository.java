package klu.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import klu.model.Users;

public interface UserRepository extends JpaRepository<Users, Integer> {

    boolean existsByEmail(String email);

    Users findByEmail(String email);
}