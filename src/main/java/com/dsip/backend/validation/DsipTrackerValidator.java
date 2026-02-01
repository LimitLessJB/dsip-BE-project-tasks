package com.dsip.backend.validation;

import com.dsip.backend.dto.DsipTrackerDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DsipTrackerValidator implements ConstraintValidator<ValidDsipTracker, DsipTrackerDto> {

    @Override
    public boolean isValid(DsipTrackerDto dto, ConstraintValidatorContext context) {
        if (dto == null) {
            return true;
        }

        boolean isValid = true;

        // TODO: ADD NECESSARY VALIDATION HERE, REMOVE THIS TEMP VALIDATION
        if (dto.getConvictionPeriodYears() != null && dto.getConvictionPeriodYears() % 2 != 0) {
            addViolation(context, "conviction_period_years", "Conviction period years must be an even number");
            isValid = false;
        }

        return isValid;
    }

    private void addViolation(ConstraintValidatorContext context, String propertyName, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(propertyName)
                .addConstraintViolation();
    }
}
