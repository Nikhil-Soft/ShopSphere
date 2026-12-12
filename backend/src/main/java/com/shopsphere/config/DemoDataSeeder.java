
package com.shopsphere.config;

import com.shopsphere.catalog.category.entity.Category;
import com.shopsphere.catalog.category.repository.CategoryRepository;
import com.shopsphere.catalog.product.entity.Product;
import com.shopsphere.catalog.product.repository.ProductRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class DemoDataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DemoDataSeeder(
            CategoryRepository categoryRepository,
            ProductRepository productRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    private record CategoryData(
            String name,
            String description,
            String brand,
            String imageUrl,
            String[] products,
            BigDecimal startingPrice
    ) {}

    @Override
    @Transactional
    public void run(String... args) {
        seedDemoData();
    }

    private void seedDemoData() {

        CategoryData[] data = {

                new CategoryData(
                        "Electronics",
                        "Electronic devices and gadgets",
                        "TechPro",
                        "https://images.unsplash.com/photo-1498049794561-7780e7231661?auto=format&fit=crop&w=800&q=80",
                        new String[]{
                                "Smartphone", "Wireless Headphones", "Bluetooth Speaker",
                                "Laptop", "Smart Watch", "Digital Camera",
                                "Tablet", "Gaming Mouse", "Mechanical Keyboard",
                                "Power Bank"
                        },
                        new BigDecimal("999")
                ),

                new CategoryData(
                        "Fashion",
                        "Latest clothing and fashion collections",
                        "UrbanStyle",
                        "https://images.unsplash.com/photo-1445205170230-053b83016050?auto=format&fit=crop&w=800&q=80",
                        new String[]{
                                "Men Casual T-Shirt", "Women Summer Dress",
                                "Men Denim Jacket", "Women Casual Top",
                                "Men Formal Shirt", "Women Jeans",
                                "Cotton Hoodie", "Printed Kurta",
                                "Winter Sweater", "Casual Shorts"
                        },
                        new BigDecimal("499")
                ),

                new CategoryData(
                        "Home & Kitchen",
                        "Products for your home and kitchen",
                        "HomeEssentials",
                        "https://images.unsplash.com/photo-1556911220-bff31c812dba?auto=format&fit=crop&w=800&q=80",
                        new String[]{
                                "Non Stick Cookware Set", "Electric Kettle",
                                "Coffee Maker", "Dinner Plate Set",
                                "Storage Container Set", "Table Lamp",
                                "Wall Clock", "Kitchen Knife Set",
                                "Water Bottle", "Bedsheet Set"
                        },
                        new BigDecimal("299")
                ),

                new CategoryData(
                        "Sports",
                        "Sports and fitness equipment",
                        "FitZone",
                        "https://images.unsplash.com/photo-1461896836934-ffe607ba8211?auto=format&fit=crop&w=800&q=80",
                        new String[]{
                                "Football", "Cricket Bat", "Badminton Racket",
                                "Yoga Mat", "Dumbbell Set", "Skipping Rope",
                                "Tennis Ball Set", "Gym Gloves",
                                "Resistance Bands", "Sports Water Bottle"
                        },
                        new BigDecimal("199")
                ),

                new CategoryData(
                        "Beauty",
                        "Beauty and personal care products",
                        "GlowCare",
                        "https://images.unsplash.com/photo-1596462502278-27bfdc403348?auto=format&fit=crop&w=800&q=80",
                        new String[]{
                                "Face Wash", "Moisturizing Cream",
                                "Sunscreen SPF 50", "Hair Shampoo",
                                "Conditioner", "Lipstick",
                                "Face Serum", "Body Lotion",
                                "Makeup Brush Set", "Face Mask"
                        },
                        new BigDecimal("149")
                ),

                new CategoryData(
                        "Accessories",
                        "Everyday fashion accessories",
                        "StyleCraft",
                        "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=800&q=80",
                        new String[]{
                                "Classic Wrist Watch", "Sunglasses",
                                "Leather Wallet", "Travel Backpack",
                                "Ladies Handbag", "Leather Belt",
                                "Silver Bracelet", "Fashion Necklace",
                                "Baseball Cap", "Card Holder"
                        },
                        new BigDecimal("299")
                ),

                new CategoryData(
                        "Books",
                        "Books for learning and entertainment",
                        "ReadMore",
                        "https://images.unsplash.com/photo-1507842217343-583bb7270b66?auto=format&fit=crop&w=800&q=80",
                        new String[]{
                                "Java Programming", "Spring Boot Guide",
                                "Clean Code", "Atomic Habits",
                                "Rich Dad Poor Dad", "The Psychology of Money",
                                "Effective Java", "Database Design",
                                "Think and Grow Rich", "The Alchemist"
                        },
                        new BigDecimal("199")
                ),

                new CategoryData(
                        "Toys",
                        "Toys and games for children",
                        "FunWorld",
                        "https://images.unsplash.com/photo-1558060370-d644479cb6f7?auto=format&fit=crop&w=800&q=80",
                        new String[]{
                                "Building Blocks", "Remote Control Car",
                                "Teddy Bear", "Puzzle Game",
                                "Toy Train Set", "Action Figure",
                                "Educational Toy", "Doll House",
                                "Kids Drawing Kit", "Board Game"
                        },
                        new BigDecimal("199")
                ),

                new CategoryData(
                        "Groceries",
                        "Daily grocery and household essentials",
                        "DailyFresh",
                        "https://images.unsplash.com/photo-1542838132-92c53300491e?auto=format&fit=crop&w=800&q=80",
                        new String[]{
                                "Basmati Rice 5kg", "Wheat Flour 5kg",
                                "Organic Sugar 1kg", "Toor Dal 1kg",
                                "Sunflower Oil 1L", "Green Tea",
                                "Coffee Powder", "Mixed Dry Fruits",
                                "Breakfast Oats", "Organic Honey"
                        },
                        new BigDecimal("99")
                ),

                new CategoryData(
                        "Footwear",
                        "Shoes and footwear for everyone",
                        "WalkStyle",
                        "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80",
                        new String[]{
                                "Men Running Shoes", "Women Sneakers",
                                "Casual Loafers", "Sports Shoes",
                                "Formal Shoes", "Flip Flops",
                                "Walking Shoes", "Women Sandals",
                                "Leather Boots", "Kids Shoes"
                        },
                        new BigDecimal("399")
                )
        };

        Map<String, Category> categories = new LinkedHashMap<>();

        for (CategoryData item : data) {

            Category category = categoryRepository.findAll()
                    .stream()
                    .filter(c -> c.getParent() == null)
                    .filter(c -> c.getName().equalsIgnoreCase(item.name()))
                    .findFirst()
                    .orElseGet(() -> {
                        Category newCategory = new Category();
                        newCategory.setName(item.name());
                        newCategory.setDescription(item.description());
                        newCategory.setActive(true);
                        return categoryRepository.save(newCategory);
                    });

            categories.put(item.name(), category);
        }

        int inserted = 0;

        for (CategoryData item : data) {

            Category category = categories.get(item.name());

            for (int i = 0; i < item.products().length; i++) {

                String sku = String.format(
                        "SHOP-%03d",
                        (categories.size() - 1) * 10 + i + 1
                );

                // Generate a unique SKU for each category and product.
                int categoryIndex = java.util.Arrays.asList(data).indexOf(item);
                sku = String.format("SHOP-%03d", categoryIndex * 10 + i + 1);

//                if (productRepository.existsBySkuIgnoreCase(sku)) {
//                    continue;
//                }
                Product product = productRepository.findBySkuIgnoreCase(sku)
                        .orElseGet(Product::new);

//                Product product = new Product();

                product.setName(item.products()[i]);
                product.setSku(sku);
                product.setBrand(item.brand());
                product.setCategory(category);
                product.setPrice(
                        item.startingPrice().add(
                                BigDecimal.valueOf((long) i * 250)
                        )
                );
                product.setDescription(
                        item.products()[i]
                                + " by " + item.brand()
                                + ". A quality product selected for ShopSphere customers."
                );
                product.setImageUrl(generateProductImageUrl(sku));
                product.setActive(true);

                productRepository.save(product);
                inserted++;
            }
        }

        System.out.println("==================================");
        System.out.println("ShopSphere Demo Data Seeder");
        System.out.println("Categories available: " + categories.size());
        System.out.println("New products inserted: " + inserted);
        System.out.println("==================================");
    }

    private String generateProductImageUrl(String sku) {
        return "https://picsum.photos/seed/" + sku + "/600/600";
    }
}
