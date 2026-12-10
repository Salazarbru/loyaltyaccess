package com.loyaltyaccess.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Las páginas estáticas se empaquetan con un timestamp fijo (reproducible build),
 * así que Last-Modified nunca cambia entre despliegues: el navegador recibe 304
 * y sigue usando una copia vieja para siempre. Se desactiva esa validación para
 * que cada despliegue sirva el contenido actual.
 */
@Configuration
public class StaticResourcesConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .setCacheControl(CacheControl.noCache())
                .setUseLastModified(false)
                .resourceChain(false);
    }
}
