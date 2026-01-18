package com.sgcm.scgcm.role;

public enum EstadoTurno {
    PROGRAMADO, //CREADO PERO NO ACTIVADO
    ACTIVADO,   //RECIBIENDO PACIENTE
    COMPLETADO, //YA PASO EL DIA
    CANCELADO //ADMIN CANECLA

}
