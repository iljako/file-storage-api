package com.ilja.filestorage.service;

import com.ilja.filestorage.dto.UserDTO;
import com.ilja.filestorage.model.User;
import com.ilja.filestorage.repository.UserRepository;
import com.ilja.filestorage.repository.hibernate.HibernateUserRepositoryImpl;

import java.util.List;
import java.util.stream.Collectors;

public class UserService {
    private final UserRepository userRepository = new HibernateUserRepositoryImpl();

    public List<UserDTO> findAll() {
        return userRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public UserDTO findById(Integer id) {
        return userRepository.findById(id)
                .map(this::convertToDTO)
                .orElse(null);
    }

    public UserDTO save(UserDTO userDTO) {
        if (userDTO.getName() == null || userDTO.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Имя пользователя не может быть пустым");
        }
        if (userDTO.getName().length() < 2 || userDTO.getName().length() > 100) {
            throw new IllegalArgumentException("Имя должно быть от 2 до 100 символов");
        }

        User user = convertToEntity(userDTO);
        User savedUser = userRepository.save(user);
        return convertToDTO(savedUser);
    }

    public void delete(Integer id) {
        userRepository.deleteById(id);
    }

    private UserDTO convertToDTO(User user) {
        return new UserDTO(user.getId(), user.getName());
    }

    private User convertToEntity(UserDTO dto) {
        User user = new User();
        user.setId(dto.getId());
        user.setName(dto.getName());
        return user;
    }
}