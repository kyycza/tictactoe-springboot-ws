package com.svi.training.tictactoe.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Min(value = 1, message = "size must be from 1 to 50.")
@Max(value = 50, message = "size must be from 1 to 50.")
@Constraint(validatedBy = {})
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface PageSize {

    String message() default "size must be from 1 to 50.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
