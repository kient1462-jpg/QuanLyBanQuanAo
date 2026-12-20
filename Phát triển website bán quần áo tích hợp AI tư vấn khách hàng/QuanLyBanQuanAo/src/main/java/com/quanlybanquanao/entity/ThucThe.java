package com.quanlybanquanao.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@MappedSuperclass @Getter @Setter
public abstract class ThucThe {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
}
