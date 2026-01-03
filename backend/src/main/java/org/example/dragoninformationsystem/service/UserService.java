package org.example.dragoninformationsystem.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.dragoninformationsystem.exception.UserNotFoundException;
import org.example.dragoninformationsystem.model.dto.OperationDto;
import org.example.dragoninformationsystem.model.entity.Operation;
import org.example.dragoninformationsystem.model.entity.User;
import org.example.dragoninformationsystem.repository.HistoryRepository;
import org.example.dragoninformationsystem.repository.UserRepository;
import org.example.dragoninformationsystem.util.Util;

import java.util.List;

@ApplicationScoped
public class UserService {
    @Inject
    private UserRepository userRepository;
    @Inject
    private HistoryRepository historyRepository;
    public List<OperationDto> getUserHistory(String username) {
        if (username.equals("admin"))
            return historyRepository.findAll().stream()
                    .map(Util::operationToDto)
                    .toList();
        User user = userRepository.findByName(username)
                .orElseThrow(UserNotFoundException::new);
        return user.getOperations().stream()
                .map(Util::operationToDto)
                .toList();
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public User createUser(String username) {
        return userRepository.save(
                new User(
                        null,
                        username,
                        List.of()
                )
        );
    }

}
