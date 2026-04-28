package com.jcaa.usersmanagement.application.service.dto.query;

import jakarta.validation.constraints.NotBlank;

//**
// 1. Eliminado @Builder de Lombok. Los records en Java ya proporcionan
 //   constructor canónico inmutable, por lo que @Builder es redundante.
 //2. Eliminado el atributo "message" de @NotBlank. La guía indica dejar
 //   los mensajes de validación por defecto, sin personalizar. */

public record GetUserByIdQuery(
   
    @NotBlank  String id) {

}
