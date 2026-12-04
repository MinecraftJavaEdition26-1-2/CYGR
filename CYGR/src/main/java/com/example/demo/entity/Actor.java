package com.example.demo.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
public class Actor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, length = 50)
    private String lastName;

    @Column(nullable = false, length = 50)
    private String firstName;

    @Column (nullable = false, length = 50)
    private String nationality;

    // Représente l'url à laquelle on peut retrouver la photo de l'acteur
    @Column(nullable = false, length = 1000)
    private String photo;

    @ManyToMany(mappedBy = "actors")
    private List<Film> films = new ArrayList<Film>();


}
