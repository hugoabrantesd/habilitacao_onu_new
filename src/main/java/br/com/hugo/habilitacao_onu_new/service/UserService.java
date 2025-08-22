package br.com.hugo.habilitacao_onu_new.service;

import br.com.hugo.habilitacao_onu_new.dto.UserDTO;
import br.com.hugo.habilitacao_onu_new.dto.UserPasswordUpdateDTO;
import br.com.hugo.habilitacao_onu_new.dto.UserUpdateDTO;
import br.com.hugo.habilitacao_onu_new.enums.Office;
import br.com.hugo.habilitacao_onu_new.model.LogModel;
import br.com.hugo.habilitacao_onu_new.model.Perfil;
import br.com.hugo.habilitacao_onu_new.model.UserModel;
import br.com.hugo.habilitacao_onu_new.repository.PerfilRepository;
import br.com.hugo.habilitacao_onu_new.repository.UserRepository;
import br.com.hugo.habilitacao_onu_new.security.AuthByTokenFIlter;
import br.com.hugo.habilitacao_onu_new.utils.LogActions;
import com.google.gson.reflect.TypeToken;
import org.dozer.DozerBeanMapper;
import org.dozer.Mapper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.validation.Valid;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@Profile(value = {"test", "prod"})
public class UserService {

    private final UserRepository userRepository;
    private final PerfilRepository perfilRepository;
    private final LogService logService;
    private final ModelMapper modelMapper;

    @Autowired
    public UserService(UserRepository userRepository,
                       PerfilRepository perfilRepository,
                       LogService logService) {
        this.userRepository = userRepository;
        this.perfilRepository = perfilRepository;
        this.logService = logService;
        this.modelMapper = new ModelMapper();
    }

    public boolean registerUser(@Valid UserModel userModel) {
        Perfil perfilSaved = null;
        try {
            userModel.setEncodePassword();
            userModel.setActive(true);
            userModel.setCreatedAt(LocalDate.now());

            final Perfil perfil = Perfil
                    .builder()
                    .office(userModel.getOffice())
                    .build();

            perfilSaved = perfilRepository.save(perfil);

            //System.out.println(perfilSaved);
            userModel.getPerfis().add(perfilSaved);
            System.out.println(userModel.getPerfis());

            userRepository.save(userModel);

            return true;

        } catch (Exception e) {
            System.out.println("ERRO AO CADASTRAR USUÁRIO");

            assert perfilSaved != null;
            perfilRepository.delete(perfilSaved);

            e.printStackTrace();
            return false;
        }
    }

    public boolean updateUser(UserUpdateDTO userUpdateDTO) {
        final Optional<UserModel> optionalUser = userRepository.findById(userUpdateDTO.getId());

        if (optionalUser.isPresent()) {
            final UserModel userFinded = optionalUser.get();


            final Office office = userUpdateDTO.getOffice();
            final Boolean isActive = userUpdateDTO.getActive();


            if (userUpdateDTO.getOffice() == null) {
                userUpdateDTO.setOffice(userFinded.getOffice());
            } else if (userUpdateDTO.getActive() == null) {
                userUpdateDTO.setActive(userFinded.getActive());
            }

            Mapper mapper = new DozerBeanMapper();
            mapper.map(userUpdateDTO, userFinded);

            //System.out.println(userFinded);
            userFinded.setUpdateddAt(LocalDate.now());

            userRepository.save(userFinded);


            String toLog = "";

            if (office != null) {
                toLog = "\nCargo: " + office.getValue().toUpperCase(Locale.ROOT);
            }
            if (isActive != null) {
                toLog += office != null ? " | Status: " + isActive : "Ativo: " + isActive;
            }

            final LogModel log = LogModel
                    .builder()
                    .action(LogActions.UPDATE_USER + ": " + userFinded.getEmail() + ": " + toLog)
                    .time(LocalDateTime.now())
                    .userEmail(AuthByTokenFIlter.userEmailRequest)
                    .build();

            logService.saveLog(log);

            return true;
        }
        return false;
    }

    public Boolean updatePassword(UserPasswordUpdateDTO userPasswordUpdateDTO) {

        final Optional<UserModel> userOptional = userRepository.findById(userPasswordUpdateDTO.getId());

        if (userOptional.isPresent()) {
            final UserModel userFinded = userOptional.get();

            if (new BCryptPasswordEncoder().matches(userPasswordUpdateDTO.getOldPassword(), userFinded.getPassword())) {
                userFinded.setEncodePassword(userPasswordUpdateDTO.getNewPassword());
                userFinded.setUpdateddAt(LocalDate.now());
                userRepository.save(userFinded);

                final LogModel log = LogModel
                        .builder()
                        .action(LogActions.UPDATE_USER_PASSWORD + ": " + userFinded.getEmail())
                        .time(LocalDateTime.now())
                        .userEmail(AuthByTokenFIlter.userEmailRequest)
                        .build();

                logService.saveLog(log);

                return true;
            }
            return false;
        }
        return null;
    }

    public boolean deleteUser(UUID id) {
        final Optional<UserModel> user = userRepository.findById(id);

        if (user.isPresent()) {
            userRepository.deleteById(id);

            final LogModel log = LogModel
                    .builder()
                    .action(LogActions.DELETE_USER + ": " + user.get().getEmail())
                    .time(LocalDateTime.now())
                    .userEmail(AuthByTokenFIlter.userEmailRequest)
                    .build();

            logService.saveLog(log);

            return true;
        }
        return false;
    }

    public boolean deleteUserByEmail(String email) {
        System.out.println("\n\n\n" + email);
        final Optional<UserModel> user = userRepository.findByEmail(email);

        if (user.isPresent()) {
            System.out.println("ACHOU");
            userRepository.delete(user.get());
            userRepository.flush();

            final LogModel log = LogModel
                    .builder()
                    .action(LogActions.DELETE_USER + ": " + user.get().getEmail())
                    .time(LocalDateTime.now())
                    .userEmail(AuthByTokenFIlter.userEmailRequest)
                    .build();

            logService.saveLog(log);

            return true;
        }
        return false;
    }

    public List<UserModel> getAllUsers() {

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        List<UserModel> usersFinded = userRepository.findAll();

        if (!usersFinded.isEmpty()) {
            List<UserDTO> userDTOS = new ArrayList<>();
            final Type type = new TypeToken<List<UserDTO>>() {
            }.getType();

            return this.modelMapper.map(usersFinded, type);
        }

        return null;
    }

    public List<UserModel> getAllUsersById(List<UUID> usersId) {
        return userRepository.findAllById(usersId);
    }

    public UserDTO getUserById(UUID id) {
        final Optional<UserModel> user = userRepository.findById(id);

        if (user.isPresent()) {
            final UserModel userModel = user.get();

            return this.modelMapper.map(userModel, UserDTO.class);
        }

        return null;
    }

    public UserModel getUserByEmail(String email) {
        System.out.println("\nCHAMOU\n");
        final Optional<UserModel> user = userRepository.findByEmail(email);
        //user.ifPresent(userModel -> System.out.println("\n\n" + userModel + "\n\n"));
        return user.orElse(null);
    }

    /*public boolean login(UserDTO userDTOlogin) {
        final Optional<UserModel> user = userRepository.findByEmail(userDTOlogin.getEmail());

        if (user.isPresent()) {
            final String userPassword = user.get().getPassword();
            boolean passwordMatched = new BCryptPasswordEncoder().matches(userDTOlogin.getPassword(), userPassword);
            return passwordMatched && user.get().getActive();
        }
        return false;
    }*/

}
