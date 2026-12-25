package org.acme.products;

import io.micronaut.runtime.Micronaut;
import org.eclipse.odi.cdi.annotation.OdiApplication;

@OdiApplication
public class Application {

    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
