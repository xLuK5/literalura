package com.aluracursos.literalura.repository;

import com.aluracursos.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


public interface IAutorRepository extends JpaRepository <Autor,Long> {
    @Query("SELECT a FROM Autor a WHERE a.fechaDeNacimiento >= :anoBusqueda ORDER BY a.fechaDeNacimiento ASC ")
    List<Autor> autorPorFecha(int anoBusqueda);
}

