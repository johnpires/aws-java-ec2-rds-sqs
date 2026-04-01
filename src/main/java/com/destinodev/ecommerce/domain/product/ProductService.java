package com.destinodev.ecommerce.domain.product;

import com.destinodev.ecommerce.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Serviço de Negócio para Produtos
 *
 * Implementa a lógica de negócio relacionada a produtos:
 * - CRUD de produtos
 * - Gerenciamento de estoque
 * - Cache distribuído
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Obtém todos os produtos com paginação
     *
     * @param pageable configuração de paginação
     * @return página de produtos
     */
    @Transactional(readOnly = true)
    public Page<Product> getAllProducts(Pageable pageable) {
        log.debug("Buscando todos os produtos com paginação: {}", pageable);
        return productRepository.findAll(pageable);
    }

    /**
     * Obtém produto por ID com cache
     *
     * @param id identificador do produto
     * @return produto encontrado
     * @throws ResourceNotFoundException se não encontrar
     */
    @Cacheable(value = "products", key = "#id")
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        log.debug("Buscando produto com ID: {}", id);
        return productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Produto não encontrado com ID: {}", id);
                    return new ResourceNotFoundException("Produto não encontrado com ID: " + id);
                });
    }

    /**
     * Obtém produto por SKU
     *
     * @param sku código de inventário
     * @return produto encontrado
     * @throws ResourceNotFoundException se não encontrar
     */
    @Transactional(readOnly = true)
    public Product getProductBySku(String sku) {
        log.debug("Buscando produto com SKU: {}", sku);
        return productRepository.findBySku(sku)
                .orElseThrow(() -> {
                    log.warn("Produto não encontrado com SKU: {}", sku);
                    return new ResourceNotFoundException("Produto não encontrado com SKU: " + sku);
                });
    }

    /**
     * Lista todos os produtos ativos
     *
     * @return lista de produtos ativos
     */
    @Transactional(readOnly = true)
    public List<Product> getActiveProducts() {
        log.debug("Buscando todos os produtos ativos");
        return productRepository.findByActiveTrue();
    }

    /**
     * Lista produtos de uma categoria
     *
     * @param category nome da categoria
     * @return lista de produtos da categoria
     */
    @Transactional(readOnly = true)
    public List<Product> getProductsByCategory(String category) {
        log.debug("Buscando produtos da categoria: {}", category);
        return productRepository.findByCategory(category);
    }

    /**
     * Lista produtos destaque
     *
     * @return lista de produtos destaque
     */
    @Transactional(readOnly = true)
    public List<Product> getFeaturedProducts() {
        log.debug("Buscando produtos destaque");
        return productRepository.findByFeaturedTrue();
    }

    /**
     * Cria um novo produto
     *
     * @param request dados do novo produto
     * @return produto criado
     */
    @CacheEvict(value = "products", allEntries = true)
    public Product createProduct(CreateProductRequest request) {
        log.info("Criando novo produto com SKU: {}", request.getSku());

        // Validar duplicação de SKU
        if (productRepository.existsBySku(request.getSku())) {
            log.warn("SKU já existe: {}", request.getSku());
            throw new IllegalArgumentException("SKU já existe no sistema");
        }

        // Mapear request para entidade
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .sku(request.getSku())
                .price(request.getPrice())
                .costPrice(request.getCostPrice())
                .quantity(request.getQuantity())
                .category(request.getCategory())
                .tags(request.getTags())
                .active(request.getActive() != null ? request.getActive() : true)
                .featured(request.getFeatured() != null ? request.getFeatured() : false)
                .reservedQuantity(0)
                .build();

        // Salvar no banco
        Product savedProduct = productRepository.save(product);
        log.info("Produto criado com sucesso. ID: {}, SKU: {}", savedProduct.getId(), savedProduct.getSku());

        return savedProduct;
    }

    /**
     * Atualiza um produto existente
     *
     * @param id identificador do produto
     * @param request dados atualizados
     * @return produto atualizado
     */
    @CacheEvict(value = "products", key = "#id")
    public Product updateProduct(Long id, CreateProductRequest request) {
        log.info("Atualizando produto ID: {}", id);

        Product product = getProductById(id);

        // Atualizar campos
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCostPrice(request.getCostPrice());
        product.setQuantity(request.getQuantity());
        product.setCategory(request.getCategory());
        product.setTags(request.getTags());
        product.setActive(request.getActive());
        product.setFeatured(request.getFeatured());

        Product updatedProduct = productRepository.save(product);
        log.info("Produto atualizado com sucesso. ID: {}", updatedProduct.getId());

        return updatedProduct;
    }

    /**
     * Delete lógico de um produto
     *
     * @param id identificador do produto
     */
    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(Long id) {
        log.info("Deletando produto ID: {}", id);

        Product product = getProductById(id);
        product.setActive(false);
        productRepository.save(product);

        log.info("Produto desativado. ID: {}", id);
    }

    /**
     * Reserva quantidade de um produto
     *
     * @param productId id do produto
     * @param quantity quantidade a reservar
     */
    public void reserveQuantity(Long productId, Integer quantity) {
        log.debug("Reservando {} unidades do produto ID: {}", quantity, productId);

        Product product = getProductById(productId);
        product.reserveQuantity(quantity);
        productRepository.save(product);

        log.info("Quantidade reservada com sucesso. Produto ID: {}, Quantidade: {}", productId, quantity);
    }

    /**
     * Libera quantidade reservada de um produto
     *
     * @param productId id do produto
     * @param quantity quantidade a liberar
     */
    public void releaseReservedQuantity(Long productId, Integer quantity) {
        log.debug("Liberando {} unidades reservadas do produto ID: {}", quantity, productId);

        Product product = getProductById(productId);
        product.releaseReservedQuantity(quantity);
        productRepository.save(product);

        log.info("Quantidade liberada com sucesso. Produto ID: {}, Quantidade: {}", productId, quantity);
    }

    /**
     * Busca produtos com estoque baixo
     *
     * @param minimumQuantity limite mínimo
     * @return lista de produtos com estoque baixo
     */
    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts(Integer minimumQuantity) {
        log.debug("Buscando produtos com estoque abaixo de: {}", minimumQuantity);
        return productRepository.findLowStockProducts(minimumQuantity);
    }

    /**
     * Obtém contagem de produtos ativos
     *
     * @return quantidade de produtos ativos
     */
    @Transactional(readOnly = true)
    public Long countActiveProducts() {
        log.debug("Contando produtos ativos");
        return productRepository.countByActiveTrue();
    }
}
