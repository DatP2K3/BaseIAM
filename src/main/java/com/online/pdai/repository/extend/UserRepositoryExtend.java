package com.online.pdai.repository.extend;

import java.util.List;

import com.online.pdai.dto.request.UserSearchRequest;
import com.online.pdai.entity.User;

public interface UserRepositoryExtend {
    List<User> search(UserSearchRequest request);

    Long count(UserSearchRequest request);
}
