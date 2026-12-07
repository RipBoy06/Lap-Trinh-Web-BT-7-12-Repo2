package vn.iotstar.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "Products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "nvarchar(255) not null")
    private String title;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "description", columnDefinition = "nvarchar(1000)")
    private String desc;

    @Column(nullable = false)
    private Double price;

    @Column(length = 500)
    private String images;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;
}
