package com.dsip.backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ ElementType.TYPE, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DsipTrackerValidator.class)
@Documented
public @interface ValidDsipTracker {
    String message() default "Invalid tracker data";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
