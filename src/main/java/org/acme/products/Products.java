package org.acme.products;

import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Repository;

import java.util.List;

@Repository
public interface Products extends CrudRepository<Product, String> {

    List<Product> findByName(String name);
}
