package com.example.ums.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ums.dto.UserDto;
import com.example.ums.entity.UserEntity;
import com.example.ums.mapper.UserMapper;
import com.example.ums.repository.IUserRepository;
import com.example.ums.exception.DuplicateUserException;
import com.example.ums.exception.UserNotFoundException;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserServiceImpl implements IUserService {

    private IUserRepository userRepository;

    @Override
    @Transactional
    public void createUser(UserDto userDto) {
        Optional<UserEntity> optionalUser = userRepository.findByEmail(userDto.getEmail());
        if (optionalUser.isPresent()) {
            throw new DuplicateUserException("User already exists with email " + userDto.getEmail());
        }
        UserEntity user = UserMapper.mapToUser(userDto, new UserEntity());
        userRepository.save(user);
    }

    @Override
    public UserDto fetchUser(String email) {
        UserEntity user = userRepository.findByEmail(email).orElseThrow(
                () -> new UserNotFoundException("User not found with email " + email));
        return UserMapper.toDto(user);
    }

    @Override
    @Transactional
    public boolean updateUser(UserDto userDto) {
        boolean isUpdated = false;
        UserEntity user = userRepository.findByEmail(userDto.getEmail()).orElseThrow(
                () -> new UserNotFoundException("User not found with email " + userDto.getEmail()));
        UserMapper.mapToUser(userDto, user);
        userRepository.save(user);
        isUpdated = true;
        return isUpdated;
    }

    @Override
    @Transactional
    public boolean deleteUser(String email) {
        UserEntity user = userRepository.findByEmail(email).orElseThrow(
                () -> new UserNotFoundException("User not found with email " + email));
        userRepository.delete(user);
        return true;
    }

    @Override
    public List<UserDto> fetchAllUsers() {
        List<UserEntity> users = userRepository.findAll();
        return users.stream().map(UserMapper::toDto).toList();
    }

}
