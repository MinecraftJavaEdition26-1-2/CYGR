package com.example.demo.api;

import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dto.ClientRequest;
import com.example.demo.dto.ClientResponse;
import com.example.demo.entity.Client;
import com.example.demo.service.ClientService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/clients")
public class ClientApiController {

    private final ClientService clientService;

    public ClientApiController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping   // GET /api/v1/clients ou /api/v1/clients?recherche=dupont
    public List<ClientResponse> list(@RequestParam(name = "recherche", required = false) String search) {
        return clientService.search(search).stream().map(ClientResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ClientResponse get(@PathVariable Long id) {
        return ClientResponse.from(clientService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ClientResponse> create(@Valid @RequestBody ClientRequest request) {
        Client client = clientService.save(request.toEntity());
        return ResponseEntity.created(URI.create("/api/v1/clients/" + client.getId()))
                .body(ClientResponse.from(client));
    }

    @PutMapping("/{id}")
    public ClientResponse update(@PathVariable Long id, @Valid @RequestBody ClientRequest request) {
        Client client = request.toEntity();
        client.setId(id);   // save() passe en mode "modification" et renvoie 404 si l'id n'existe pas
        return ClientResponse.from(clientService.save(client));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        clientService.delete(id);
    }
}