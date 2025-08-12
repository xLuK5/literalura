package com.aluracursos.literalura.repository;

import com.aluracursos.literalura.model.RegistroDeLibros;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;


public interface ILibroRepository extends JpaRepository<RegistroDeLibros,Long> {


    @Query("SELECT l FROM RegistroDeLibros l WHERE LOWER(l.idioma) = LOWER(:idioma)")
    List<RegistroDeLibros> findByIdioma(String idioma);




}
