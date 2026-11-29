//package com.chaukas.user;
//
//import com.chaukas.auth.dto.CreateUserRequest;
//import com.chaukas.auth.dto.UserResponse;
//import com.chaukas.exception.UserAlreadyExistsException;
//import com.chaukas.user.model.User;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class UserService {
//    private final UserRepository userRepository;
//
//    @Transactional
//    public UserResponse createUser(CreateUserRequest request) {
//        if (userRepository.findByEmail(request.email()).isPresent()) {
//            throw new UserAlreadyExistsException(request.email());
//        }
//
//        User user = new User(request.name(), request.email(), request.phone());
//        userRepository.save(user);
//        UserResponse userResponse = new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone());
////       after persist/save, the generated ID is available on the managed entity.
////       So we can use same ref var user, it will now hve id also
//        return userResponse;
//    }
//}
