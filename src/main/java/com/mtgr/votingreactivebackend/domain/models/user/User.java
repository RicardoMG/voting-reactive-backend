package com.mtgr.votingreactivebackend.domain.models.user;

import com.mtgr.votingreactivebackend.domain.models.user.valueobjects.UserAlias;
import com.mtgr.votingreactivebackend.domain.models.user.valueobjects.UserId;
import com.mtgr.votingreactivebackend.domain.models.user.valueobjects.UserName;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class User {

    private UserId userId;
    private UserName userName;
    private UserAlias userAlias;
}
