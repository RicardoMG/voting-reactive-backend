package com.mtgr.pollreactivebackend.domain.models.user;

import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserAlias;
import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserId;
import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserName;
import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserPassword;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class User {

    private UserId userId;
    private UserName userName;
    private UserAlias userAlias;
    private UserPassword userPassword;
}
