package com.quanlybanquanao.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity @Getter @Setter
public class MauSac extends ThucThe {
    @NotBlank @Size(max = 50)
    private String tenMau;
    @Pattern(regexp = "#[0-9A-Fa-f]{6}")
    private String maHex = "#000000";
}
