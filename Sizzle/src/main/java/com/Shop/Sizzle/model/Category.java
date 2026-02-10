package com.Shop.Sizzle.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Entity(name = "categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long categoryId;
    @NotBlank(message = "Category Name must not be blank.")
    @Size(min = 5,message = "Category Name must contain more than 5 characters.")
    String categoryName;
    @OneToMany(mappedBy = "category",cascade=CascadeType.ALL)
    private List<Product> products;
}
