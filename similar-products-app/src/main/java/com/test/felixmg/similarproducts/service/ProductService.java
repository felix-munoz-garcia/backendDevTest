package com.test.felixmg.similarproducts.service;

import com.test.felixmg.similarproducts.dto.ProductDetail;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService {

    private final WebClient webClient;

    public Flux<ProductDetail> getSimilarProducts(String productId) {
        return webClient.get() //Indica que será una petición de tipo get()
                .uri("/product/{productId}/similarids", productId)
                .retrieve() //Ejecuta la petición y extrae el contenido
                .bodyToMono(String[].class) // Obtiene el array de IDs similares
                .timeout(Duration.ofSeconds(2)) // Resiliencia: si el mock tarda > 2s, cortamos
                .flatMapMany(Flux::fromArray) // Convierte el array .bodyToMono(String[].class) en un Flux de IDs
                //.flatMap(id -> getProductDetail(id), 5) -> Sugerencia Intelli J :Lambda can be replaced with method reference
                .flatMap(this::getProductDetail, 5) // Max 5 peticiones simultáneas
                .onErrorResume(e -> {
                    log.error("Error obteniendo IDs similares para {}: {}", productId, e.getMessage());
                    return Flux.empty(); // Si falla el principal se devuelve lista vacía
                });
    }

    private Mono<ProductDetail> getProductDetail(String id) {
        return webClient.get()
                .uri("/product/{productId}", id)
                .retrieve()
                .bodyToMono(ProductDetail.class)
                .timeout(Duration.ofMillis(800)) //Tiempo límite de 0,8s: si tarda más se cancela la petición
                .onErrorResume(e -> {
                    log.warn("No se pudo obtener detalle del producto {}: {}", id, e.getMessage());
                    return Mono.empty();
                });
    }
}