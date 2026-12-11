package com.dangerarmy.loginregisterapp.repo;

import com.dangerarmy.loginregisterapp.model.UserRoles;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRolesRepo extends JpaRepository< UserRoles , Integer> {

    @Caching(evict = {
            @CacheEvict(value = "userRole",key = "#entity.userModel.id"),
            @CacheEvict(value = "allAdmins", allEntries = true)
    })
    @Override
    <S extends UserRoles> S save(S entity);

    @Cacheable(value = "userRole", key = "#userid")
    @Query(value = "SELECT roles FROM user_roles WHERE user_id = :userid",nativeQuery = true)
    List<String> getRoles(@Param("userid") int userid);
}
