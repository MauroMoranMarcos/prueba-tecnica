package es.merlinsoftware.pojo;

public class ProductCombined {

    Long productId;
    Long availableStock;
    Double productSales;

    public ProductCombined(Long productId, Long availableStock, Double productSales) {
        this.productId = productId;
        this.availableStock = availableStock;
        this.productSales = productSales;
    }

    public Long getProductId() {
        return productId;
    }

    public Long getAvailableStock() {
        return availableStock;
    }

    public Double getProductSales() {
        return productSales;
    }
}
