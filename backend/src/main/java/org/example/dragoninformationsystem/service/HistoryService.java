package org.example.dragoninformationsystem.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import liquibase.logging.mdc.customobjects.History;
import org.example.dragoninformationsystem.model.entity.Operation;
import org.example.dragoninformationsystem.model.entity.User;
import org.example.dragoninformationsystem.model.enums.OperationStatus;
import org.example.dragoninformationsystem.repository.HistoryRepository;
import org.example.dragoninformationsystem.repository.UserRepository;

import java.util.List;

@ApplicationScoped
public class HistoryService {
    @Inject
    private HistoryRepository historyRepository;
    @Inject
    private UserRepository userRepository;

    public void createOperation(Operation operation) {
        historyRepository.save(operation);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void saveRejectedOperation(String username) {
        User user = userRepository.findByName(username)
                .orElseGet(() -> userRepository.save(
                        new User(
                            null,
                            username,
                            List.of()
                        )
                ));

        Operation operation = new Operation(
                null,
                OperationStatus.REJECTED,
                user,
                0
        );

        historyRepository.save(operation);
    }
}
