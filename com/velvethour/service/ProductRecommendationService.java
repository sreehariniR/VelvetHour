package com.velvethour.service;

import com.velvethour.model.salon.Product;
import com.velvethour.model.salon.Service;
import com.velvethour.model.salon.Salon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class for recommending products based on services booked.
 */
public class ProductRecommendationService {
    private Map<String, List<String>> serviceProductMappings;
    private Map<String, Product> productCatalog;

    public ProductRecommendationService() {
        this.serviceProductMappings = new HashMap<>();
        this.productCatalog = new HashMap<>();
        initializeServiceProductMappings();
    }

    /**
     * Gets recommended products for a specific service.
     * @param service Service to get recommendations for
     * @param salon Salon to get products from
     * @return List of recommended products
     */
    public List<Product> getRecommendedProducts(Service service, Salon salon) {
        List<Product> recommendations = new ArrayList<>();

        if (service == null || salon == null) return recommendations;

        // 1) Try mapping by serviceId
        String sid = service.getServiceId();
        List<String> recommendedProductIds = sid != null ? serviceProductMappings.get(sid) : null;

        // 2) If none, try mapping by normalized service name keys (e.g. "keratin treatment" -> "keratin_treatment_service")
        if ((recommendedProductIds == null || recommendedProductIds.isEmpty()) && service.getName() != null) {
            String normalized = service.getName().toLowerCase().replaceAll("[^a-z0-9]+", "_") + "_service";
            recommendedProductIds = serviceProductMappings.get(normalized);
        }

        // 3) If still none, try to match any mapping key containing words from the service name
        if ((recommendedProductIds == null || recommendedProductIds.isEmpty()) && service.getName() != null) {
            String lowerName = service.getName().toLowerCase();
            for (String key : serviceProductMappings.keySet()) {
                if (lowerName.contains(key.replaceAll("_service$", "").replaceAll("_", " "))) {
                    recommendedProductIds = serviceProductMappings.get(key);
                    break;
                }
            }
        }

        // 4) If we have product IDs from mappings, pick products from salon catalog
        if (recommendedProductIds != null && !recommendedProductIds.isEmpty()) {
            for (String productId : recommendedProductIds) {
                for (Product product : salon.getProducts()) {
                    if (product.getProductId().equals(productId)) {
                        recommendations.add(product);
                        break;
                    }
                }
            }
        }

        // 5) Fallback: try keyword-based matches from the service name
        if (recommendations.isEmpty() && service.getName() != null) {
            String[] words = service.getName().toLowerCase().split("[^a-z0-9]+");
            recommendations.addAll(findProductsByKeywords(salon, words));
        }

        // 6) Final fallback: return top stocked / highest priced products from the salon (up to 5)
        if (recommendations.isEmpty()) {
            salon.getProducts().stream()
                .filter(p -> p.getStock() > 0)
                .sorted((p1, p2) -> Double.compare(p2.getPrice(), p1.getPrice()))
                .limit(5)
                .forEach(recommendations::add);
        }

        return recommendations;
    }

    /**
     * Gets recommended products for multiple services (combo recommendations).
     * @param services List of services
     * @param salon Salon to get products from
     * @return List of recommended products
     */
    public List<Product> getComboRecommendations(List<Service> services, Salon salon) {
        List<Product> recommendations = new ArrayList<>();
        Map<String, Product> productMap = new HashMap<>();
        
        // Collect all recommended products for all services
        for (Service service : services) {
            List<Product> serviceRecommendations = getRecommendedProducts(service, salon);
            for (Product product : serviceRecommendations) {
                productMap.put(product.getProductId(), product);
            }
        }
        
        recommendations.addAll(productMap.values());
        return recommendations;
    }

    /**
     * Gets essential products for a service (products that should be purchased).
     * @param service Service to get essentials for
     * @param salon Salon to get products from
     * @return List of essential products
     */
    public List<Product> getEssentialProducts(Service service, Salon salon) {
        List<Product> essentials = new ArrayList<>();
        
        // Define essential products for specific services
        switch (service.getName().toLowerCase()) {
            case "keratin treatment":
                essentials.addAll(findProductsByKeywords(salon, "keratin", "shampoo", "conditioner"));
                break;
            case "full color":
                essentials.addAll(findProductsByKeywords(salon, "color", "shampoo", "conditioner", "protection"));
                break;
            case "precision haircut":
                essentials.addAll(findProductsByKeywords(salon, "styling", "hair", "spray"));
                break;
            case "manicure":
                essentials.addAll(findProductsByKeywords(salon, "nail", "polish", "cream", "oil"));
                break;
            case "pedicure":
                essentials.addAll(findProductsByKeywords(salon, "foot", "cream", "scrub", "oil"));
                break;
        }
        
        return essentials;
    }

    /**
     * Creates a product bundle for a service.
     * @param service Service to create bundle for
     * @param salon Salon to get products from
     * @return List of products in the bundle
     */
    public List<Product> createServiceBundle(Service service, Salon salon) {
        List<Product> bundle = new ArrayList<>();
        
        // Add essential products
        bundle.addAll(getEssentialProducts(service, salon));
        
        // Add recommended products
        bundle.addAll(getRecommendedProducts(service, salon));
        
        // Remove duplicates
        Map<String, Product> uniqueProducts = new HashMap<>();
        for (Product product : bundle) {
            uniqueProducts.put(product.getProductId(), product);
        }
        
        return new ArrayList<>(uniqueProducts.values());
    }

    /**
     * Calculates bundle discount for purchasing recommended products with a service.
     * @param service Service being booked
     * @param products List of products being purchased
     * @return Discount percentage (0-100)
     */
    public double calculateBundleDiscount(Service service, List<Product> products) {
        List<Product> recommendedProducts = getRecommendedProducts(service, service.getSalon());
        
        int matchingProducts = 0;
        for (Product product : products) {
            if (recommendedProducts.stream().anyMatch(p -> p.getProductId().equals(product.getProductId()))) {
                matchingProducts++;
            }
        }
        
        // Offer discount based on how many recommended products are purchased
        if (matchingProducts >= 3) {
            return 15.0; // 15% discount for 3+ recommended products
        } else if (matchingProducts >= 2) {
            return 10.0; // 10% discount for 2 recommended products
        } else if (matchingProducts >= 1) {
            return 5.0;  // 5% discount for 1 recommended product
        }
        
        return 0.0; // No discount
    }

    /**
     * Finds products by keywords in name or description.
     * @param salon Salon to search in
     * @param keywords Keywords to search for
     * @return List of matching products
     */
    private List<Product> findProductsByKeywords(Salon salon, String... keywords) {
        List<Product> matches = new ArrayList<>();
        
        for (Product product : salon.getProducts()) {
            String productText = (product.getName() + " " + product.getDescription()).toLowerCase();
            
            for (String keyword : keywords) {
                if (productText.contains(keyword.toLowerCase())) {
                    matches.add(product);
                    break; // Add product only once even if multiple keywords match
                }
            }
        }
        
        return matches;
    }

    /**
     * Initializes the service-product mappings.
     */
    private void initializeServiceProductMappings() {
        // Keratin Treatment recommendations
        List<String> keratinProducts = new ArrayList<>();
        keratinProducts.add("keratin_shampoo");
        keratinProducts.add("keratin_conditioner");
        keratinProducts.add("sulfate_free_shampoo");
        serviceProductMappings.put("keratin_service", keratinProducts);
        
        // Hair Coloring recommendations
        List<String> colorProducts = new ArrayList<>();
        colorProducts.add("color_safe_shampoo");
        colorProducts.add("color_protecting_conditioner");
        colorProducts.add("uv_protection_spray");
        serviceProductMappings.put("color_service", colorProducts);
        
        // Haircut recommendations
        List<String> haircutProducts = new ArrayList<>();
        haircutProducts.add("styling_gel");
        haircutProducts.add("heat_protection_spray");
        haircutProducts.add("shampoo_conditioner_set");
        serviceProductMappings.put("haircut_service", haircutProducts);
        
        // Manicure recommendations
        List<String> manicureProducts = new ArrayList<>();
        manicureProducts.add("nail_polish_set");
        manicureProducts.add("hand_cream");
        manicureProducts.add("cuticle_oil");
        serviceProductMappings.put("manicure_service", manicureProducts);
        
        // Pedicure recommendations
        List<String> pedicureProducts = new ArrayList<>();
        pedicureProducts.add("foot_cream");
        pedicureProducts.add("foot_scrub");
        pedicureProducts.add("nail_polish_set");
        serviceProductMappings.put("pedicure_service", pedicureProducts);
    }

    /**
     * Adds a service-product recommendation mapping.
     * @param serviceId Service ID
     * @param productId Product ID to recommend
     */
    public void addServiceProductMapping(String serviceId, String productId) {
        serviceProductMappings.computeIfAbsent(serviceId, k -> new ArrayList<>()).add(productId);
    }

    /**
     * Removes a service-product recommendation mapping.
     * @param serviceId Service ID
     * @param productId Product ID to remove from recommendations
     */
    public void removeServiceProductMapping(String serviceId, String productId) {
        List<String> products = serviceProductMappings.get(serviceId);
        if (products != null) {
            products.remove(productId);
        }
    }
}

