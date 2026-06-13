package com.lexecuador.dto; import java.time.LocalDate; public record ActuacionRequest(LocalDate fecha,String descripcion,LocalDate proximaFecha,String tipoActuacion,Long procesoId){}
