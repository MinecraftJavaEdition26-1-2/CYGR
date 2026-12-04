package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Actor;
import com.example.demo.entity.Film;
import com.example.demo.exception.exception.ResourceNotFoundException;
import java.util.List;
import com.example.demo.repository.ActorRepository;

@Service
public class ActorService {

    private final ActorRepository actorRepository;

    public ActorService(ActorRepository actorRepository){
        this.actorRepository = actorRepository;
    }

    public List<Actor> findAll(){
        return  actorRepository.findAll();
    }

    public void save(Actor actor){
        actorRepository.save(actor);
    }

    public Actor findById(long id){
        return actorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Acteur introuvable (id " + id + ")"));
    }

    // C'est Film qui possède la relation (table film_actor) : on retire d'abord
    // l'acteur des films où il joue, sinon la suppression échoue (clé étrangère).
    @Transactional
    public void deleteById(long id){
        Actor actor = findById(id);
        for (Film film : actor.getFilms()) {
            film.getActors().remove(actor);
        }
        actorRepository.delete(actor);
    }
}
