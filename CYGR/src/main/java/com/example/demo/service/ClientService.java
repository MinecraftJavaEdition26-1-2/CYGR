package com.example.demo.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.RegistrationRequest;
import com.example.demo.entity.Client;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.exception.ResourceNotFoundException;
import com.example.demo.repository.ClientRepository;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoyaltyCardService loyaltyCardService;

    public ClientService(ClientRepository clientRepository, PasswordEncoder passwordEncoder,
                         LoyaltyCardService loyaltyCardService){
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.loyaltyCardService = loyaltyCardService;
    }

    // Nouveau client (inscription, admin ou API) : sa carte de fidélité est créée en même temps
    private Client create(Client client) {
        return loyaltyCardService.createCard(clientRepository.save(client));
    }

    // Inscription : on hashe le mot de passe avant de l'enregistrer
    @Transactional // le client et sa carte sont enregistrés ensemble, ou pas du tout
    public Client register(RegistrationRequest dto) {
        if (clientRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessRuleException("Cet email est déjà utilisé");
        }
        Client client = new Client();
        client.setLastName(dto.getLastName());
        client.setFirstName(dto.getFirstName());
        client.setEmail(dto.getEmail());
        client.setBirthDate(dto.getBirthDate());
        client.setStudent(dto.isStudent());
        client.setPassword(passwordEncoder.encode(dto.getPassword()));
        return create(client);
    }

    // Connexion : matches() re-hashe le mot de passe saisi avec le salt du hash stocké et compare
    public Client authenticate(String email, String password) {
        // On vérifie le mail
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessRuleException("Email ou mot de passe incorrect"));
        // On vérifie le mot de passe
        if (!passwordEncoder.matches(password, client.getPassword())) {
            throw new BusinessRuleException("Email ou mot de passe incorrect");
        }
        // Si on arrive jusque ici le client est valide on le renvoie
        return client;
    }

    public List<Client> findAll(){
        return clientRepository.findAll();
    }

    @Transactional
    public Client save(Client client){
        if (client.getId() == null) {          // création
            return create(client);
        }
        Client existing = findById(client.getId());   // modification
        existing.setLastName(client.getLastName());
        existing.setFirstName(client.getFirstName());
        existing.setEmail(client.getEmail());
        existing.setBirthDate(client.getBirthDate());
        existing.setStudent(client.isStudent());
        return clientRepository.save(existing);
    }


    @Transactional
    public void delete(Long id){
        Client client = findById(id); // lève une BusinessRuleException si l'id n'existe pas

        // on ne supprime pas un client qui a des réservations
        if (!client.getReservations().isEmpty()) {
            throw new BusinessRuleException("Impossible de supprimer " + client.getFirstName() + " " + client.getLastName()
                    + " : ce client a " + client.getReservations().size() + " réservation(s)");
        }

        clientRepository.delete(client); // la carte de fidélité est supprimée avec.
    }

    public Client findById(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Client introuvable (id " + id + ")"));
    }


    public List<Client> search(String text) {
    if (text == null || text.isBlank()) {
        return clientRepository.findAll();
    }
    return clientRepository.findByLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrFirstNameContainingIgnoreCase(text, text,text);
}

}
