package kg.devcats.paysystem.paysystemaggregatorapi.config.security.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api/auth")
public class AuthDocumentationController {

    @Operation(
        summary = "Login with form-data",
        requestBody = @RequestBody(
            required = true,
            content = @Content(
                mediaType = "application/x-www-form-urlencoded",
                schema = @Schema(
                    type = "object",
                    requiredMode = Schema.RequiredMode.REQUIRED
                ),
                schemaProperties = {
                    @SchemaProperty(
                        name = "email",
                        schema = @Schema(type = "string", example = "admin")
                    ),
                    @SchemaProperty(
                        name = "password",
                        schema = @Schema(type = "string", example = "qwerty")
                    )
                }
            )
        )
    )
    @PostMapping(
        value = "/login",
        consumes = "application/x-www-form-urlencoded"
    )
    public void loginDocOnly() {
    }
}
