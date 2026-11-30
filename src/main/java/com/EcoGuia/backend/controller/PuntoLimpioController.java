package com.EcoGuia.backend.controller;

import com.EcoGuia.backend.model.PuntoLimpio;
import com.EcoGuia.backend.repository.PuntoLimpioRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/puntos")
@CrossOrigin(origins = "*")
public class PuntoLimpioController {

    private final PuntoLimpioRepository puntoLimpioRepository;

    public PuntoLimpioController(PuntoLimpioRepository puntoLimpioRepository) {
        this.puntoLimpioRepository = puntoLimpioRepository;
    }

    @GetMapping
    public List<PuntoLimpio> listarTodos() {
        return puntoLimpioRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PuntoLimpio> obtenerPorId(@PathVariable Long id) {
        Optional<PuntoLimpio> punto = puntoLimpioRepository.findById(id);
        return punto.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<PuntoLimpio> crear(@Valid @RequestBody PuntoLimpio puntoLimpio) {
        return ResponseEntity.ok(puntoLimpioRepository.save(puntoLimpio));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<PuntoLimpio> actualizar(@PathVariable Long id, @Valid @RequestBody PuntoLimpio puntoActualizado) {
        return puntoLimpioRepository.findById(id).map(punto -> {
            punto.setNombre(puntoActualizado.getNombre());
            punto.setDireccion(puntoActualizado.getDireccion());
            punto.setMunicipio(puntoActualizado.getMunicipio());
            punto.setHorario(puntoActualizado.getHorario());
            punto.setLatitud(puntoActualizado.getLatitud());
            punto.setLongitud(puntoActualizado.getLongitud());
            return ResponseEntity.ok(puntoLimpioRepository.save(punto));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (puntoLimpioRepository.existsById(id)) {
            puntoLimpioRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}