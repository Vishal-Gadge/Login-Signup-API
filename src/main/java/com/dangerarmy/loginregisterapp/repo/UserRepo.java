package com.dangerarmy.loginregisterapp.repo;

import java.util.List;
import java.util.Optional;

import com.dangerarmy.loginregisterapp.dto.AdminReqUsers;
import com.dangerarmy.loginregisterapp.model.UserModel;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface UserRepo extends JpaRepository<UserModel,Integer>{

    @Cacheable(value = "user" ,unless = "#result == null", key = "#email")
    Optional<UserModel> findByEmail(String email);

    @Caching(
            put = @CachePut(value = "user", key = "#entity.email"),
            evict = @CacheEvict(value = "allUsers", allEntries = true)
    )
    @Override
    <S extends UserModel> S save(S entity);


    //to show to admin 
    //get all users
    @Cacheable(value = "allUsers")
    @Query(value = "SELECT id as id, username as username, email as email FROM user_model",nativeQuery = true)
    List<AdminReqUsers> getAllUsersExceptPass();

    //get all admins
    @Cacheable(value = "allAdmins")
    @Query(value ="SELECT u.id,u.username,u.email FROM user_model u JOIN user_roles r ON u.id=r.user_id where r.roles = 'ADMIN'", nativeQuery = true)
    List<AdminReqUsers> getAllAdmins();
}
