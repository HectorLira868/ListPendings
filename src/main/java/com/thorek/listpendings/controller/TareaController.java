package com.thorek.listpendings.controller;

import com.thorek.listpendings.dto.CrearTareaDTO;
import com.thorek.listpendings.dto.TareaDTO;
import com.thorek.listpendings.model.Tarea;
import com.thorek.listpendings.repository.TareaRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tareas")
@CrossOrigin(origins = "*") // Permitir peticiones desde cualquier origen (útil para frontend)
public class TareaController {

    @Autowired
    private TareaRepository tareaRepository;

    // GET: Obtener todas las tareas
    @GetMapping
    public ResponseEntity<List<TareaDTO>> obtenerTodasLasTareas(
            @RequestParam(required = false) Boolean completada) {

        List<Tarea> tareas;

        // Si se proporciona el parámetro "completada", filtramos por ese estado
        if (completada != null) {
            tareas = tareaRepository.findByCompletada(completada);
        } else {
            tareas = tareaRepository.findAll();
        }

        // Convertir las entidades a DTOs
        List<TareaDTO> tareasDTO = tareas.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(tareasDTO);
    }

    // GET: Obtener una tarea por ID
    @GetMapping("/{id}")
    public ResponseEntity<TareaDTO> obtenerTareaPorId(@PathVariable Long id) {
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tarea no encontrada con id: " + id));

        return ResponseEntity.ok(convertirADTO(tarea));
    }

    // POST: Crear una nueva tarea
    @PostMapping
    public ResponseEntity<TareaDTO> crearTarea(@Valid @RequestBody CrearTareaDTO crearTareaDTO) {
        Tarea nuevaTarea = new Tarea();
        nuevaTarea.setTitulo(crearTareaDTO.getTitulo());
        nuevaTarea.setDescripcion(crearTareaDTO.getDescripcion());
        nuevaTarea.setCompletada(false);
        nuevaTarea.setFechaCreacion(LocalDateTime.now());
        nuevaTarea.setFechaActualizacion(LocalDateTime.now());

        Tarea tareaGuardada = tareaRepository.save(nuevaTarea);

        return new ResponseEntity<>(convertirADTO(tareaGuardada), HttpStatus.CREATED);
    }

    // PUT: Actualizar una tarea existente
    @PutMapping("/{id}")
    public ResponseEntity<TareaDTO> actualizarTarea(
            @PathVariable Long id,
            @Valid @RequestBody CrearTareaDTO crearTareaDTO) {

        Tarea tareaExistente = tareaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tarea no encontrada con id: " + id));

        tareaExistente.setTitulo(crearTareaDTO.getTitulo());
        tareaExistente.setDescripcion(crearTareaDTO.getDescripcion());
        tareaExistente.setFechaActualizacion(LocalDateTime.now());

        Tarea tareaActualizada = tareaRepository.save(tareaExistente);

        return ResponseEntity.ok(convertirADTO(tareaActualizada));
    }

    // PATCH: Marcar/desmarcar tarea como completada
    @PatchMapping("/{id}/completar")
    public ResponseEntity<TareaDTO> cambiarEstadoCompletada(
            @PathVariable Long id,
            @RequestParam boolean completada) {

        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tarea no encontrada con id: " + id));

        tarea.setCompletada(completada);
        tarea.setFechaActualizacion(LocalDateTime.now());

        Tarea tareaActualizada = tareaRepository.save(tarea);

        return ResponseEntity.ok(convertirADTO(tareaActualizada));
    }

    // DELETE: Eliminar una tarea
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTarea(@PathVariable Long id) {
        if (!tareaRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Tarea no encontrada con id: " + id);
        }

        tareaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // DELETE: Eliminar todas las tareas (¡cuidado con este endpoint!)
    @DeleteMapping
    public ResponseEntity<Void> eliminarTodasLasTareas() {
        tareaRepository.deleteAll();
        return ResponseEntity.noContent().build();
    }

    // Método privado para convertir entidad a DTO
    private TareaDTO convertirADTO(Tarea tarea) {
        TareaDTO dto = new TareaDTO();
        dto.setId(tarea.getId());
        dto.setTitulo(tarea.getTitulo());
        dto.setDescripcion(tarea.getDescripcion());
        dto.setCompletada(tarea.isCompletada());
        dto.setFechaCreacion(tarea.getFechaCreacion());
        dto.setFechaActualizacion(tarea.getFechaActualizacion());
        return dto;
    }
}
