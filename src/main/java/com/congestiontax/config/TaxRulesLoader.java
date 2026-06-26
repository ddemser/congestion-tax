package com.congestiontax.config;

import com.congestiontax.model.TaxRules;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.InputStream;

@Configuration
public class TaxRulesLoader {

    private static final Logger log = LoggerFactory.getLogger(TaxRulesLoader.class);

    @Value("${app.tax-rules.file:config/tax-rules.json}")
    private String taxRulesFilePath;

    @Bean
    public TaxRules taxRules() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        File externalFile = new File(taxRulesFilePath);
        if (externalFile.exists()) {
            log.info("Loading tax rules from external file: {}", externalFile.getAbsolutePath());
            return mapper.readValue(externalFile, TaxRules.class);
        }

        // Fall back to classpath (useful for tests)
        log.warn("External file '{}' not found, falling back to classpath resource.", taxRulesFilePath);
        ClassPathResource classpath = new ClassPathResource("tax-rules.json");
        try (InputStream is = classpath.getInputStream()) {
            return mapper.readValue(is, TaxRules.class);
        }
    }
}
