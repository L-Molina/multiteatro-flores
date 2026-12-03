package com.tpouade.multiteatro.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.tpouade.multiteatro.dto.ImagenSubidaDTO;
import com.tpouade.multiteatro.exception.RecursoNoEncontradoException;
import com.tpouade.multiteatro.model.Obra;
import com.tpouade.multiteatro.model.Usuario;
import com.tpouade.multiteatro.security.AutorizacionService;
import com.tpouade.multiteatro.security.ContextoSesion;
import com.tpouade.multiteatro.service.ImagenStorageService;
import com.tpouade.multiteatro.service.ObraService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("api/obras")
public class ObraController {

    private final ObraService obraService;
    private final ImagenStorageService imagenStorageService;
    private final ContextoSesion contextoSesion;
    private final AutorizacionService autorizacionService;

    public ObraController(ObraService obraService, ImagenStorageService imagenStorageService,
                          ContextoSesion contextoSesion,
                          AutorizacionService autorizacionService) {
        this.obraService = obraService;
        this.imagenStorageService = imagenStorageService;
        this.contextoSesion = contextoSesion;
        this.autorizacionService = autorizacionService;
    }

    // Publico: la cartelera se puede ver sin iniciar sesion.
    @GetMapping
    public List<Obra> getAllObras() {
        return obraService.findAll();
    }

    // Publico: detalle de la obra para la portada / cartelera.
    @GetMapping("{id}")
    public Obra getObra(@PathVariable Long id) {
        return obraService.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Obra no encontrada"));
    }

    @PostMapping
    public Obra createObra(@RequestBody Obra obra, HttpServletRequest request) {
        Usuario actual = contextoSesion.usuarioActual(request);
        autorizacionService.requiereRol(actual, Usuario.Rol.ADMIN);
        if (obra.getPublicada() == null) obra.setPublicada(Boolean.TRUE);
        if (obra.getPreventa() == null) obra.setPreventa(Boolean.TRUE);
        return obraService.save(obra);
    }

    /**
     * Sube la imagen/afiche de una obra y devuelve la URL publica que se guarda
     * en obra.imagen_url / obra.afiche_url. Se usa antes del alta o edicion.
     */
    @PostMapping("imagen")
    public ImagenSubidaDTO subirImagen(@RequestParam(value = "archivo", required = false) MultipartFile archivo,
            HttpServletRequest request) {
        Usuario actual = contextoSesion.usuarioActual(request);
        autorizacionService.requiereRol(actual, Usuario.Rol.ADMIN);
        ImagenStorageService.ArchivoGuardado guardada = imagenStorageService.guardar(archivo);
        String url = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/uploads/obras/")
                .path(guardada.nombreFisico())
                .toUriString();
        return new ImagenSubidaDTO(guardada.nombreOriginal(), url);
    }

    @PutMapping("{id}")
    public Obra updateObra(@PathVariable Long id, @RequestBody Obra cambios, HttpServletRequest request) {
        Usuario actual = contextoSesion.usuarioActual(request);
        autorizacionService.requiereRol(actual, Usuario.Rol.ADMIN);
        Obra obra = obraService.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Obra no encontrada"));

        obra.setTitulo(cambios.getTitulo());
        obra.setTipo(cambios.getTipo());
        obra.setPrecio(cambios.getPrecio());
        obra.setClasificacion(cambios.getClasificacion());
        obra.setDescripcion(cambios.getDescripcion());
        obra.setDuracionMinutos(cambios.getDuracionMinutos());
        if (cambios.getImagenUrl() != null) obra.setImagenUrl(cambios.getImagenUrl());
        if (cambios.getAficheUrl() != null) obra.setAficheUrl(cambios.getAficheUrl());
        if (cambios.getElenco() != null) obra.setElenco(cambios.getElenco());
        if (cambios.getGenero() != null) obra.setGenero(cambios.getGenero());
        if (cambios.getPublicada() != null) obra.setPublicada(cambios.getPublicada());
        if (cambios.getPreventa() != null) obra.setPreventa(cambios.getPreventa());
        if (cambios.getLayout() != null) obra.setLayout(cambios.getLayout());
        return obraService.save(obra);
    }

    @DeleteMapping("{id}")
    public void deleteObra(@PathVariable Long id, HttpServletRequest request) {
        Usuario actual = contextoSesion.usuarioActual(request);
        autorizacionService.requiereRol(actual, Usuario.Rol.ADMIN);
        obraService.eliminar(id);
    }
}
