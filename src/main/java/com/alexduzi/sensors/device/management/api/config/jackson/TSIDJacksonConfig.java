package com.alexduzi.sensors.device.management.api.config.jackson;

import io.hypersistence.tsid.TSID;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ser.std.ToStringSerializer;


@Configuration
public class TSIDJacksonConfig {

    // no sprint boot 4 se usa o tools.jackson.* e para serializar o TSID para string é feita dessa maneira
    // pode se usar assim @JsonSerialize(using = ToStringSerializer.class) em cima do atributo na classe
    @Bean
    public JsonMapperBuilderCustomizer tsidCustomizer() {
        return builder -> builder.addModule(
                new tools.jackson.databind.module.SimpleModule()
                        .addSerializer(TSID.class, ToStringSerializer.instance)
                        .addDeserializer(TSID.class, new ValueDeserializer<>() {
                            @Override
                            public TSID deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
                                String raw = p.getValueAsString();
                                return (raw == null || raw.isBlank()) ? null : TSID.from(raw);
                            }
                        })
        );
    }
}
