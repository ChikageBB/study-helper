package ru.itis.studyhelper.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "resend")
public record ResendProperties(

        @Valid
        Api api,

        @NotBlank
        @Email
        String from
) {
    public record Api(

            @NotBlank
            String key
    ) {}
}
