package com.thorek.listpendings.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TareaDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private boolean completada;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

}
