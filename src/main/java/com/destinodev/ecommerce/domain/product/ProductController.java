package com.destinodev.ecommerce.domain.product;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller REST para Produtos
 *
 * Endpoints públicos para consulta de produtos
 *
 * Base: /api/v1/products
 *
 * @author Destinodev
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Products", description = "Gerenciamento de Produtos do E-commerce")
public class ProductController {

    private final ProductService productService;

    /**
     * Lista todos os produtos com paginação
     *
     * @param pageable configuração de paginação
     * @return página com produtos
     */
    @GetMapping
    @Operation(summary = "Listar todos os produtos", description = "Retorna lista paginada de todos os produtos")
    @ApiResponse(responseCode = "200", description = "Produtos retornados com sucesso")
    public ResponseEntity<Page<ProductDTO>> getAllProducts(
            @Parameter(description = "Configuração de paginação") Pageable pageable) {
        log.debug("GET /api/v1/products - Listando todos os produtos");

        Page<Product> products = productService.getAllProducts(pageable);
        Page<ProductDTO> dtos = products.map(this::mapToDTO);

        return ResponseEntity.ok(dtos);
    }

    /**
     * Obtém um produto específico por ID
     *
     * @param id identificador do produto
     * @return produto encontrado
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obter produto por ID", description = "Retorna os detalhes de um produto específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produto encontrado",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado")
    })
    public ResponseEntity<ProductDTO> getProductById(
            @PathVariable @Parameter(description = "ID do produto") Long id) {
        log.debug("GET /api/v1/products/{} - Obtendo produto", id);

        Product product = productService.getProductById(id);
        return ResponseEntity.ok(mapToDTO(product));
    }

    /**
     * Obtém um produto por SKU
     *
     * @param sku código de inventário
     * @return produto encontrado
     */
    @GetMapping("/sku/{sku}")
    @Operation(summary = "Obter produto por SKU", description = "Retorna os detalhes de um produto pelo seu SKU")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produto encontrado"),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado")
    })
    public ResponseEntity<ProductDTO> getProductBySku(
            @PathVariable @Parameter(description = "SKU do produto") String sku) {
        log.debug("GET /api/v1/products/sku/{} - Obtendo produto por SKU", sku);

        Product product = productService.getProductBySku(sku);
        return ResponseEntity.ok(mapToDTO(product));
    }

    /**
     * Lista produtos ativos
     *
     * @return lista de produtos ativos
     */
    @GetMapping("/active")
    @Operation(summary = "Listar produtos ativos", description = "Retorna lista de todos os produtos ativos")
    @ApiResponse(responseCode = "200", description = "Produtos ativos retornados")
    public ResponseEntity<List<ProductDTO>> getActiveProducts() {
        log.debug("GET /api/v1/products/active - Listando produtos ativos");

        List<ProductDTO> products = productService.getActiveProducts()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(products);
    }

    /**
     * Lista produtos de uma categoria
     *
     * @param category nome da categoria
     * @return lista de produtos da categoria
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "Listar produtos por categoria", description = "Retorna produtos de uma categoria específica")
    @ApiResponse(responseCode = "200", description = "Produtos da categoria retornados")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(
            @PathVariable @Parameter(description = "Nome da categoria") String category) {
        log.debug("GET /api/v1/products/category/{} - Listando produtos da categoria", category);

        List<ProductDTO> products = productService.getProductsByCategory(category)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(products);
    }

    /**
     * Lista produtos destaque
     *
     * @return lista de produtos destaque
     */
    @GetMapping("/featured")
    @Operation(summary = "Listar produtos destaque", description = "Retorna produtos marcados como destaque")
    @ApiResponse(responseCode = "200", description = "Produtos destaque retornados")
    public ResponseEntity<List<ProductDTO>> getFeaturedProducts() {
        log.debug("GET /api/v1/products/featured - Listando produtos destaque");

        List<ProductDTO> products = productService.getFeaturedProducts()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(products);
    }

    /**
     * Cria um novo produto (requer autenticação)
     *
     * @param request dados do novo produto
     * @return produto criado
     */
    @PostMapping
    @Operation(summary = "Criar novo produto", description = "Cria um novo produto no sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Produto criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "409", description = "SKU já existe")
    })
    public ResponseEntity<ProductDTO> createProduct(
            @Valid @RequestBody CreateProductRequest request) {
        log.info("POST /api/v1/products - Criando novo produto");

        Product product = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDTO(product));
    }

    /**
     * Atualiza um produto existente (requer autenticação)
     *
     * @param id identificador do produto
     * @param request dados atualizados
     * @return produto atualizado
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar produto", description = "Atualiza um produto existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produto atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado")
    })
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable @Parameter(description = "ID do produto") Long id,
            @Valid @RequestBody CreateProductRequest request) {
        log.info("PUT /api/v1/products/{} - Atualizando produto", id);

        Product product = productService.updateProduct(id, request);
        return ResponseEntity.ok(mapToDTO(product));
    }

    /**
     * Deleta um produto (requer autenticação)
     *
     * @param id identificador do produto
     * @return resposta sem conteúdo
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar produto", description = "Remove um produto do sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Produto deletado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado")
    })
    public ResponseEntity<Void> deleteProduct(
            @PathVariable @Parameter(description = "ID do produto") Long id) {
        log.info("DELETE /api/v1/products/{} - Deletando produto", id);

        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Mapeia entidade Product para DTO
     *
     * @param product entidade de produto
     * @return DTO do produto
     */
    private ProductDTO mapToDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .sku(product.getSku())
                .price(product.getPrice())
                .availableQuantity(product.getAvailableQuantity())
                .imageUrl(product.getImageUrl())
                .thumbnailUrl(product.getThumbnailUrl())
                .category(product.getCategory())
                .active(product.getActive())
                .featured(product.getFeatured())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
