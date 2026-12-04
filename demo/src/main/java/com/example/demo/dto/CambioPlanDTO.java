package com.example.demo.dto;

public record CambioPlanDTO(
        Integer planId, // id del plan elegido (tb_plan)
        String sede) { // si viene vacía se mantiene la sede actual
}
