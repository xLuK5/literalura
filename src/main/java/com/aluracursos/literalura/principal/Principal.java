package com.aluracursos.literalura.principal;

import com.aluracursos.literalura.model.Autor;
import com.aluracursos.literalura.model.DatosResultados;
import com.aluracursos.literalura.model.RegistroDeLibros;
import com.aluracursos.literalura.repository.IAutorRepository;
import com.aluracursos.literalura.repository.ILibroRepository;
import com.aluracursos.literalura.service.ConsumoAPI;
import com.aluracursos.literalura.service.ConvierteDatos;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private  ILibroRepository libroRepository;
    private IAutorRepository autorRepository;
    private List<RegistroDeLibros> libros;
    private List<Autor> autores;

    private final String URL_BASE = "http://gutendex.com/books/";
    private ConvierteDatos conversor = new ConvierteDatos();


    public Principal(ILibroRepository repository, IAutorRepository autorRepository) {
        this.libroRepository = repository;
        this.autorRepository = autorRepository;
    }


    public void muestraElMenu() {

        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    \n\n 📚 Menú Literalura
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un año
                    5 - Listar libros por idioma
                    0 - Salir
                    """;
            try {
                System.out.println(menu);
                opcion = teclado.nextInt();
                teclado.nextLine();
            } catch (Exception e){
                System.out.println("Ingresa una opcion valida");

            }



            switch (opcion) {
                case 1:
                    buscarLibro();
                    break;
                case 2:
                    consultarLibros();
                    break;
                case 3:
                    consultarAutores();
                    break;
                case 4:
                    consultarAutoresPorAno();
                    break;
                case 5:
                    consultarLibrosLenguaje();
                    break;
                case 0:
                    System.out.println("Cerrando la aplicacion...");
                    break;
                default:
                    System.out.println("Opcion invalida");
            }
        }
    }

    // Extrae los datos de un libro
    private DatosResultados getDatosLibro() {
        System.out.println("Ingrese el nombre del libro");
        var busqueda = teclado.nextLine().toLowerCase().replace(" ","%20");
        var json = consumoAPI.obtenerDatos(URL_BASE +
                "?search=" +
                busqueda);

        DatosResultados respuesta = conversor.obtenerDatos(json, DatosResultados.class);
        return respuesta;
    }

    // Busca un libro y guarda infromacion en la BD en sus tablas correspondientes
    private void buscarLibro()
    {
        DatosResultados datosLibro = getDatosLibro();

        try {
            RegistroDeLibros libro = new RegistroDeLibros(datosLibro.resultados().get(0));
            Autor author = new Autor(datosLibro.resultados().get(0).autor().get(0));

            System.out.println("""
                    -----LIBRO-----
                        titulo: %s
                        author: %s
                        lenguaje: %s
                        descargas: %s
                    ----------------
                    """.formatted(libro.getTitulo(),
                    libro.getAutor(),
                    libro.getIdioma(),
                    libro.getNumeroDeDescargas().toString()));

            libroRepository.save(libro);
            autorRepository.save(author);

        }catch (Exception e){
            System.out.println("no se encontro ese libro");
        }

    }

    // Trae los libros guardados en la BD
    private void consultarLibros() {
        libros = libroRepository.findAll();
        libros.stream().forEach(l -> {
            System.out.println("""
                        -----LIBRO-----
                        Titulo: %s
                        Author: %s
                        Lenguaje: %s
                        Descargas: %s
                        ---------------
                    """.formatted(l.getTitulo(),
                    l.getAutor(),
                    l.getIdioma(),
                    l.getNumeroDeDescargas().toString()));
        });
    }

    // Trae todos los autores de los libros consultados en la BD
    private void consultarAutores() {
        autores = autorRepository.findAll();
        autores.stream().forEach(a -> {
            System.out.println("""
                        Autor: %s
                        Año de nacimiento: %s
                        Año de defuncion: %s
                    """.formatted(a.getNombre(),
                    a.getFechaDeNacimiento().toString(),
                    a.getFechaDeFallecimiento().toString()));
        });
    }

    // Trae a los autores apartir de cierto año
    public void consultarAutoresPorAno()
    {
        System.out.println("Ingresa el año a partir del cual buscar:");
        var anoBusqueda = teclado.nextInt();
        teclado.nextLine();

        List<Autor> authors = autorRepository.autorPorFecha(anoBusqueda);
        authors.forEach( a -> {
            System.out.println("""
                    Nombre: %s
                    Fecha de nacimiento: %s
                    Fecha de defuncion: %s
                    """.formatted(a.getNombre(),a.getFechaDeNacimiento().toString(),a.getFechaDeFallecimiento().toString()));
        });
    }


    private void consultarLibrosLenguaje()
    {
        System.out.println("""
                ****************************************************************    
                    Selcciona el lenguaje de los libros que deseas consultar
                ****************************************************************
                1 - En (Ingles)
                2 - Es (Español)
                """);

        try {

            var opcion2 = teclado.nextInt();
            teclado.nextLine();

            switch (opcion2) {
                case 1:
                    libros = libroRepository.findByIdioma("en");
                    break;
                case 2:
                    libros = libroRepository.findByIdioma("es");
                    break;

                default:
                    System.out.println("Ingresa una opcion valida");
            }

            libros.stream().forEach(l -> {
                System.out.println("""    
                        -----LIBRO-----
                        Titulo: %s
                        Author: %s
                        Lenguaje: %s
                        Descargas: %s
                        ---------------
                    """.formatted(l.getTitulo(),
                        l.getAutor(),
                        l.getIdioma(),
                        l.getNumeroDeDescargas().toString()));
            });

        } catch (Exception e){
            System.out.println("Ingresa un valor valido");
        }
    }



}
