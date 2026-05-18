package ua.ies.smartslot.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ua.ies.smartslot.dto.UserResponseDTO;
import ua.ies.smartslot.dto.CreateUserDTO;
import ua.ies.smartslot.dto.UpdateUserDTO;
import ua.ies.smartslot.dto.UpdateUserPasswordDTO;
import ua.ies.smartslot.enums.Role;
import ua.ies.smartslot.model.Invite;
<<<<<<< HEAD
import ua.ies.smartslot.model.User;
=======
import ua.ies.smartslot.model.Park;
import ua.ies.smartslot.model.User;
import ua.ies.smartslot.repository.ParkRepository;
>>>>>>> origin/develop
import ua.ies.smartslot.repository.UserRepository;

@Service
public class UserService {
    
    private final UserRepository userRepository;
<<<<<<< HEAD
=======
    private final ParkRepository parkRepository;
>>>>>>> origin/develop

    @Autowired
    private PasswordEncoder passwordEncoder;

<<<<<<< HEAD
    public UserService(UserRepository userRepository){
        this.userRepository= userRepository;
=======
    public UserService(UserRepository userRepository, ParkRepository parkRepository){
        this.userRepository= userRepository;
        this.parkRepository= parkRepository;
>>>>>>> origin/develop
    }

    public User saveUser(CreateUserDTO userDTO) {
        return createAndSaveUser(userDTO, Role.CLIENT);
    }

    public User saveInvitedUser(CreateUserDTO userDTO, Invite invite) {
        User user= createAndSaveUser(userDTO, Role.MANAGER);

        invite.setUser(user);

        return user;
    }

    private User createAndSaveUser(CreateUserDTO userDTO, Role role) {
<<<<<<< HEAD
=======
        if(userRepository.existsByEmail(userDTO.getEmail())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email já usado");
        }
>>>>>>> origin/develop
        String hashedPassword = passwordEncoder.encode(userDTO.getPassword());

        User user = new User(
            userDTO.getName(),
            userDTO.getEmail(),
            hashedPassword,
            role
        );

        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id){
<<<<<<< HEAD
        userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));
=======
        User user= userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        Park park= user.getPark();

        if(park != null){
            parkRepository.delete(park);
        }
        
>>>>>>> origin/develop
        userRepository.deleteById(id);
    }

    public UserResponseDTO getUserProfile(Long id){
        User user= userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

<<<<<<< HEAD
        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail());
=======
        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail(), user.getRole());
>>>>>>> origin/develop
    }

    public UserResponseDTO updateUserProfile(Long id, UpdateUserDTO dto){
        User user= userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        if (dto.getName() != null) {
            user.setName(dto.getName());
        }

        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        userRepository.save(user);

<<<<<<< HEAD
        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail());
=======
        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail(), user.getRole());
>>>>>>> origin/develop
    }

    public void updateClientPassword(Long id, UpdateUserPasswordDTO dto) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Utilizador não encontrado"));

        if (dto.getOldPassword() == null || dto.getNewPassword() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "A password antiga e a nova password são obrigatórias");
        }

        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "A password antiga está incorreta");
        }

        if (dto.getOldPassword().equals(dto.getNewPassword())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "A nova password não pode ser igual à antiga");
        }

        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }
}
