package org.example.dragoninformationsystem;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.example.dragoninformationsystem.model.dto.DragonCreateDTO;
import org.example.dragoninformationsystem.model.dto.UploadRequest;
import org.example.dragoninformationsystem.repository.DragonRepository;

@ApplicationScoped
public class ValidatorUploadedUniqueName implements ConstraintValidator<UploadedUniqueName, UploadRequest> {
    @Inject
    private DragonRepository dragonRepository;

    @Override
    public boolean isValid(UploadRequest uploadRequest, ConstraintValidatorContext constraintValidatorContext) {
        if (uploadRequest.dragons() == null || uploadRequest.dragons().length == 0) {
            return false;
        }
        for (DragonCreateDTO dto: uploadRequest.dragons()) {
            if (!dragonRepository.isNameUnique(dto.name())) {
                return false;
            }
        }

        return true;
    }
}
