package com.example.demo.major.config;

import com.example.demo.core.support.web.ResultData;
import com.example.demo.core.support.web.ResultErrors;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringDocConfig {

    @Bean
    public OpenApiCustomizer openApiCustomizer() {
        return openApi -> {
            openApi.getPaths().values().forEach(
                    pathItem -> pathItem.readOperations().forEach(
                            operation -> {
                                openApi.getComponents().getSchemas().putAll(ModelConverters.getInstance().read(ResultData.class));
                                openApi.getComponents().getSchemas().putAll(ModelConverters.getInstance().read(ResultErrors.class));

                                Schema<ResultErrors> errorSchema = new Schema<>();
                                errorSchema.set$ref("ResultErrors");

                                operation.getResponses()
                                        .addApiResponse("400", createResponse("Bad Request", errorSchema))
                                        .addApiResponse("401", createResponse("Unauthorized", errorSchema))
                                        .addApiResponse("403", createResponse("Forbidden", errorSchema))
                                        .addApiResponse("500", createResponse("Internal Server Error", errorSchema))
                                ;
                            }
                    )
            );
        };
    }


    private ApiResponse createResponse(String description, Schema<?> schema) {
        return new ApiResponse()
                .description(description)
                .content(
                        new Content().addMediaType(
                                org.springframework.http.MediaType.APPLICATION_JSON_VALUE
                                , new MediaType().schema(schema)
                        )
                );
    }
}
