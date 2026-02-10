package com.Shop.Sizzle.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@Entity
@NoArgsConstructor
public class Product {

    @NotBlank
    @Size(min =3, message = "Product Name must have atleast 2 characters")
    private String productName;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long productId;

    @Size(min =3, message = "Product Name must have atleast 6 characters")
    private String description;
    private String quantity;
    private Integer price;
    private double specialPrice;
    private double discount;
    private String image;

    @ManyToOne
    @JoinColumn(name="category_id")
    private Category category;
}
