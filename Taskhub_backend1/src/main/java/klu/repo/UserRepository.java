package klu.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import klu.model.Users;

import java.util.List;

public interface UserRepository extends JpaRepository<Users, Integer> {

    boolean existsByEmail(String email);

    Users findByEmail(String email);

    List<Users> findByFullnameContainingIgnoreCaseOrEmailContainingIgnoreCase(String fullname, String email);
}