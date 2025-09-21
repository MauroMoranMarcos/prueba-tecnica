package es.merlinsoftware;

import es.merlinsoftware.pojo.ProductCombined;
import es.merlinsoftware.pojo.ProductSales;
import es.merlinsoftware.pojo.ProductStock;

import java.util.*;
import java.util.stream.Collectors;

public class Solution {

    public static List<Long> sortProductsByScores(int stockWeight, int salesWeight,
                                                  List<ProductStock> productsStockInformation,
                                                  List<ProductSales> productsSalesInformation) {

        List<Long> productsSorted = new ArrayList<>();

        // Comprobamos que ambas listas recibidas no están vacías
        if (productsStockInformation.isEmpty() || productsSalesInformation.isEmpty()) {
            throw new IllegalArgumentException();
        }

        // Comprobamos que los parámetros de peso no son inferiores a 0 ni mayores que 100
        if (stockWeight < 0 || salesWeight < 0 || stockWeight > 100 || salesWeight > 100) {
            throw new IllegalArgumentException();
        }

        // Comprobamos que la suma de los pesos no supere las 100 unidades
        if (stockWeight + salesWeight != 100) {
            throw new IllegalArgumentException();
        }

        // Comprobamos que las listas de productos hagan referencia a los mismos IDs de producto
        List<Long> productStockListIds = new ArrayList<>();
        List<Long> productSalesListIds = new ArrayList<>();

        productsStockInformation.forEach(productStock -> {productStockListIds.add(productStock.getProductId());});
        productsSalesInformation.forEach(productSales -> {productSalesListIds.add(productSales.getProductId());});

        if (productStockListIds.isEmpty() || productSalesListIds.isEmpty()) {
            throw new IllegalArgumentException();
        }

        if (productStockListIds.size() != productSalesListIds.size()) {
            throw new IllegalArgumentException();
        }

        Collections.sort(productStockListIds);
        Collections.sort(productSalesListIds);

        if (!productStockListIds.equals(productSalesListIds)) {
            throw new IllegalArgumentException();
        }

        // Caso base 1: se le da un peso de 100 a la cantidad de stock
        if (stockWeight == 100 && salesWeight == 0) {
            productsStockInformation.sort(Comparator.comparing(ProductStock::getAvailableStock).reversed());

            productsStockInformation.forEach(productStock -> {productsSorted.add(productStock.getProductId());});

            return  productsSorted;
        }

        // Caso base 2: se le da un peso de 100 a la cantidad de ventas
        if (stockWeight == 0 && salesWeight == 100) {
            productsSalesInformation.sort(Comparator.comparing(ProductSales::getSalesAmount).reversed());

            productsSalesInformation.forEach(productSales -> {productsSorted.add(productSales.getProductId());});

            return  productsSorted;
        }

        Map<Long, Double> salesMap = productsSalesInformation.stream()
                .collect(Collectors.toMap(ProductSales::getProductId, ProductSales::getSalesAmount));

        List<ProductCombined> productsCombined = new ArrayList<>(productsStockInformation.stream()
                .filter(productStockInfo -> salesMap.containsKey(productStockInfo.getProductId()))
                .map(productStockInfo -> new ProductCombined(productStockInfo.getProductId(), productStockInfo.getAvailableStock(), salesMap.get(productStockInfo.getProductId())))
                .toList());

        // Caso base 3: se le da el mismo peso a ambos criterios (50/50)
        if (stockWeight == salesWeight) {

            productsCombined.sort(Comparator.comparingDouble((ProductCombined product) ->
                    product.getAvailableStock() + product.getProductSales()).reversed());

            productsSorted.addAll(productsCombined.stream().map(ProductCombined::getProductId).toList());

        }

        // Caso general
        if (stockWeight != salesWeight) {

            productsCombined.sort(Comparator.comparingDouble((ProductCombined product) -> (
                    (product.getAvailableStock() * stockWeight/100.0)) +
                            (product.getProductSales() * salesWeight/100.0))
                    .reversed());

            productsSorted.addAll(productsCombined.stream().map(ProductCombined::getProductId).toList());

        }

        return productsSorted;
    }

}
