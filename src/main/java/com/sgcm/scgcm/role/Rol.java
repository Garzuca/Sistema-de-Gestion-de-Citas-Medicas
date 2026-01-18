package com.sgcm.scgcm.role;

public enum Rol {
    ADMIN("ADMIN"),
    MEDICO("MEDICO"),
    RECEPCIONISTA("RECEPCIONISTA");

    private final String valor;

    Rol(String valor){
        this.valor=valor;
    }

    public String getValor(){
        return valor;
    }
}
