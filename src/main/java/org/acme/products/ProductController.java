package org.acme.products;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Delete;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.List;

@Singleton
@Controller("/products")
@ExecuteOn(TaskExecutors.BLOCKING)
public class ProductController {

    private final Products products;

    @Inject
    public ProductController(Products products) {
        this.products = products;
    }

    @Post
    public HttpResponse<Product> save(@Body Product product) {
        return HttpResponse.created(products.save(product));
    }

    @Get("/{id}")
    public HttpResponse<Product> find(String id) {
        return products.findById(id)
                .map(HttpResponse::ok)
                .orElseGet(HttpResponse::notFound);
    }

    @Get
    public List<Product> findAll() {
        return products.findAll().toList();
    }

    @Get("/search{?name}")
    public List<Product> search(@QueryValue String name) {
        return products.findByName(name);
    }

    @Delete("/{id}")
    public HttpResponse<?> delete(String id) {
        products.deleteById(id);
        return HttpResponse.noContent();
    }
}
