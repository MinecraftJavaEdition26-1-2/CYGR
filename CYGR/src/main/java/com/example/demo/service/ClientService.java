package com.example.demo.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.InscriptionRequest;
import com.example.demo.entity.Client;
import com.example.demo.exception.RegleMetierException;
import com.example.demo.exception.exception.RessourceIntrouvableException;
import com.example.demo.repository.ClientRepository;

@Service
public class ClientService {
    
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final CarteFideliteService carteFideliteService;

    public ClientService(ClientRepository clientRepository, PasswordEncoder passwordEncoder,
                         CarteFideliteService carteFideliteService){
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.carteFideliteService = carteFideliteService;
    }

    // Nouveau client (inscription, admin ou API) : sa carte de fidélité est créée en même temps
    private Client creer(Client client) {
        return carteFideliteService.creerCarte(clientRepository.save(client));
    }

    // Inscription : on hashe le mot de passe avant de l'enregistrer
    @Transactional // le client et sa carte sont enregistrés ensemble, ou pas du tout
    public Client inscrire(InscriptionRequest dto) {
        if (clientRepository.existsByEmail(dto.getEmail())) {
            throw new RegleMetierException("Cet email est déjà utilisé");
        }
        Client client = new Client();
        client.setNom(dto.getNom());
        client.setPrenom(dto.getPrenom());
        client.setEmail(dto.getEmail());
        client.setDateNaissance(dto.getDateNaissance());
        client.setEtudiant(dto.isEtudiant());
        client.setMotDePasse(passwordEncoder.encode(dto.getMotDePasse()));
        return creer(client);
    }

    // Connexion : matches() re-hashe le mot de passe saisi avec le salt du hash stocké et compare
    public Client connecter(String email, String motDePasse) {
        // On vérifie le mail
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new RegleMetierException("Email ou mot de passe incorrect"));
        // On vérifie le mot de passe
        if (!passwordEncoder.matches(motDePasse, client.getMotDePasse())) {
            throw new RegleMetierException("Email ou mot de passe incorrect");
        }
        // Si on arrive jusque ici le client est valide on le renvoie
        return client;
    }

    public List<Client> findAll(){
        return clientRepository.findAll();
    }

    @Transactional
    public Client enregistrer(Client client){
        if (client.getId() == null) {          // création
            return creer(client);
        }
        Client existant = findById(client.getId());   // modification
        existant.setNom(client.getNom());
        existant.setPrenom(client.getPrenom());
        existant.setEmail(client.getEmail());
        existant.setDateNaissance(client.getDateNaissance());
        existant.setEtudiant(client.isEtudiant());
        return clientRepository.save(existant);
    }


    @Transactional
    public void supprimer(Long id){
        Client client = findById(id); // lève une RegleMetierException si l'id n'existe pas

        // on ne supprime pas un client qui a des réservations
        if (!client.getReservations().isEmpty()) {
            throw new RegleMetierException("Impossible de supprimer " + client.getPrenom() + " " + client.getNom()
                    + " : ce client a " + client.getReservations().size() + " réservation(s)");
        }

        clientRepository.delete(client); // la carte de fidélité est supprimée avec.
    }

    public Client findById(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Client introuvable (id " + id + ")"));
    }


    public List<Client> rechercher(String texte) {
    if (texte == null || texte.isBlank()) {
        return clientRepository.findAll();
    }
    return clientRepository.findByNomContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPrenomContainingIgnoreCase(texte, texte,texte);
}

}
