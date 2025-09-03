package com.team9.fitness.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Diet {

    private Long id;
    private Long belongTo;
    private String name;
    private Integer weight;
    private Integer calories;

}
