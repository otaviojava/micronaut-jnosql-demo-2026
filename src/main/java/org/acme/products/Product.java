package org.acme.products;

import jakarta.nosql.Column;
import jakarta.nosql.Entity;
import jakarta.nosql.Id;

@Entity
public record Product(@Id String id, @Column String name) {
}
