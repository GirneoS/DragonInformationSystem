package org.example.dragoninformationsystem;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.example.dragoninformationsystem.repository.DragonRepository;

@ApplicationScoped
public class ValidatorUniqueName implements ConstraintValidator<UniqueName, String> {
    @Inject
    private DragonRepository dragonRepository;
    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        if(value == null || value.isBlank())
            return true;

        return dragonRepository.isNameUnique(value);
    }
}
