package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.Client;


public interface ClientRepository extends JpaRepository<Client,Long>{
    List<Client> findByLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrFirstNameContainingIgnoreCase(String lastName, String email, String firstName);
    Optional<Client> findByEmail(String email);
    boolean existsByEmail(String email);
    List<Client> findByCardIsNull();
}
