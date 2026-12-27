package org.example.orm.service;

import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ProfileService extends CrudService<Profile,ProfileInput> {
    private final AcademyRepositories r;
    public ProfileService(AcademyRepositories r) {
        super(r.profiles);
        this.r = r;
    }

    protected Profile newEntity() {
        return new Profile();
    }

    protected void apply(Profile e,  ProfileInput d) {
                e.setUser(require(r.users,d.userId()));
        e.setBio(d.bio());
        e.setAvatarUrl(d.avatarUrl());
    }

    protected Map<String,Object> view(Profile e) {
        return map("id",e.getId(),"userId",e.getUser().getId(),"bio",e.getBio(),"avatarUrl",e.getAvatarUrl());
    }
}