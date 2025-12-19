## 📌 Overview

This module demonstrates a clean and production-ready implementation of a One-to-Many relationship using Spring Boot, JPA, and DTOs.

Key Focus Areas:

- One-to-Many & Many-to-One mapping
 
- Fetching parent with all children

- Using DTOs to avoid infinite JSON recursion

- Performance-aware data fetching

- Interview-grade design decisions

## 🧠 Problem Statement

We want to model and expose the following relationship:

Category → Products

Rules:

- One Category can have many Products

- Each Product belongs to exactly one Category

API should return:

- Category details

- All products under that category

Avoid:

- Recursive JSON responses

- Overfetching

- Exposing JPA entities directly

## 📁 Tech Stack

- Java 17+

- Spring Boot

- Spring Data JPA

- Hibernate

- MySQL / H2

- REST API

- DTO Pattern

## 🧱 Database Design

`category table
id | name`

`product table
id | name | price | category_id (FK)`


### 📌 Foreign key always lives on the MANY side (product.category_id)

## 🔗 Entity Relationship Mapping
Category (Inverse Side)


@Entity
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<Product> products;
}

Product (Owning Side)

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private double price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
}

## 🧠 Important Design Decisions
Why mappedBy?

- Prevents Hibernate from creating an extra join table

- Clearly defines ownership

- Relationship is owned by Product via foreign key

Why List<Product> in Category?

- It is not stored as a column

- Hibernate dynamically loads products using:

- SELECT * FROM product WHERE category_id = ?

- Acts as a logical view, not physical storage

## ⚠️ Why NOT Return Entities Directly?

Returning entities causes:

- Infinite JSON recursion

- Tight coupling with DB schema

- Performance issues

- Security risks

## ❌ Bad:

    Category → Products → Category → Products → 💥


## ✅ Solution:

DTOs

📦 DTO Design (Best Practice)

`ProductDTO`
public class ProductDTO {

    private Long id;
    private String name;
    private double price;

    public ProductDTO(Long id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }
}

CategoryResponseDTO
public class CategoryResponseDTO {

    private Long id;
    private String name;
    private List<ProductDTO> products;

    public CategoryResponseDTO(Long id, String name, List<ProductDTO> products) {
        this.id = id;
        this.name = name;
        this.products = products;
    }
}


📌 No bidirectional references

📌 No recursion

📌 Clean API response

🔍 Repository (Fetch Join to Avoid N+1)

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.products WHERE c.id = :id")
    Category findCategoryWithProducts(Long id);
}

Why Fetch Join?

Loads Category + Products in one query

Prevents:

LazyInitializationException

N+1 query problem

⚙️ Service Layer (DTO Mapping)
@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public CategoryResponseDTO getCategoryWithProducts(Long id) {

        Category category = categoryRepository.findCategoryWithProducts(id);

        if (category == null) {
            throw new RuntimeException("Category not found");
        }

        List<ProductDTO> productDTOs = category.getProducts()
                .stream()
                .map(p -> new ProductDTO(
                        p.getId(),
                        p.getName(),
                        p.getPrice()
                ))
                .toList();

        return new CategoryResponseDTO(
                category.getId(),
                category.getName(),
                productDTOs
        );
    }
}

🌐 REST API Endpoint
Fetch Category with Products
GET /categories/{id}

Sample Response
```
{
"id": 1,
"name": "Electronics",
"products": [
{
"id": 10,
"name": "iPhone 15",
"price": 75000
},
{
"id": 11,
"name": "MacBook Air",
"price": 120000
}
]
}
```

✔️ No recursion
✔️ DTO-based
✔️ Performance-friendly
✔️ Production-ready

## 🚀 Key Learnings

- One-to-Many is implemented using Many-to-One + FK

- @ManyToOne is always the owning side

- mappedBy avoids duplicate relationship handling

- FetchType.LAZY should be the default

- DTOs are mandatory in real-world APIs

- Fetch joins solve N+1 & lazy loading issues