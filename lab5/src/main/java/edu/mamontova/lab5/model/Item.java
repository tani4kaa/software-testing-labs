package edu.mamontova.lab5.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String name;
    private String code;
    private Integer quantity;
    private Double price;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Item(String name, String code, Integer quantity, Double price) {
        this.name = name;
        this.code = code;
        this.quantity = quantity;
        this.price = price;
        this.createdAt = LocalDateTime.now();
    }
}