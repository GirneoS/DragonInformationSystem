package org.example.dragoninformationsystem;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = ValidatorUploadedUniqueName.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface UploadedUniqueName {
    String message() default "Name must be unique";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
