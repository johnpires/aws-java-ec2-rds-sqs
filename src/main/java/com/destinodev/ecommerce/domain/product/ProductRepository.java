package com.destinodev.ecommerce.domain.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository de Produto
 *
 * Interface para acesso a dados de produtos no banco de dados
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Busca produto por SKU
     *
     * @param sku código de inventário
     * @return opcional com o produto
     */
    Optional<Product> findBySku(String sku);

    /**
     * Busca todos os produtos ativos
     *
     * @return lista de produtos ativos
     */
    List<Product> findByActiveTrue();

    /**
     * Busca produtos por categoria
     *
     * @param category categoria do produto
     * @return lista de produtos da categoria
     */
    List<Product> findByCategory(String category);

    /**
     * Busca produtos destaque
     *
     * @return lista de produtos destaque
     */
    List<Product> findByFeaturedTrue();

    /**
     * Busca produtos por nome (case-insensitive)
     *
     * @param name nome ou parte do nome
     * @return lista de produtos encontrados
     */
    List<Product> findByNameIgnoreCaseContaining(String name);

    /**
     * Busca produtos com quantidade disponível
     *
     * @return lista de produtos com estoque
     */
    @Query("SELECT p FROM Product p WHERE p.quantity > (p.reservedQuantity + :threshold)")
    List<Product> findProductsWithAvailableStock(@Param("threshold") Integer threshold);

    /**
     * Busca produtos com estoque baixo
     *
     * @param minimumQuantity quantidade mínima considerada como baixa
     * @return lista de produtos com estoque baixo
     */
    @Query("SELECT p FROM Product p WHERE p.quantity <= :minimumQuantity AND p.active = true")
    List<Product> findLowStockProducts(@Param("minimumQuantity") Integer minimumQuantity);

    /**
     * Conta produtos ativos
     *
     * @return quantidade de produtos ativos
     */
    Long countByActiveTrue();

    /**
     * Verifica existência por SKU
     *
     * @param sku código de inventário
     * @return true se existe
     */
    boolean existsBySku(String sku);
}
