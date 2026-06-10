package com.mtgr.pollreactivebackend.usecases.post_user.application;

import com.mtgr.pollreactivebackend.domain.models.user.User;
import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserId;
import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserName;
import com.mtgr.pollreactivebackend.usecases.post_user.rest.PostUserResponse;
import lombok.Builder;
import lombok.With;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PostUserService {

    public Mono<PostUserResponse> upsertProfile(PostUserCommand command) {
        //validate data
        //save data into database
        //build result

        return buildAggregator(command)
                .flatMap(this::saveData)
                .flatMap(this::doStuff)
                .flatMap(this::buildResponse);
    }

    private Mono<UpsertUserServiceProfileSeriviceAggregator> buildAggregator(PostUserCommand command) {
        System.out.println(command);

        User userProfile = null;
        try {
            userProfile =
                    User.builder()
                            .userId(UserId.fromString(command.id()))
                            .userName(UserName.of(command.name()))
                            .build();
        } catch (Exception e) {
            System.out.println("## ERROR trying to build UserProfile");
            System.out.println(e);
        }

        return Mono.just(UpsertUserServiceProfileSeriviceAggregator.builder()
                .user(userProfile)
                .build());
    }

    private Mono<UpsertUserServiceProfileSeriviceAggregator> saveData(UpsertUserServiceProfileSeriviceAggregator aggregator) {
        return Mono.just(aggregator);
    }

    private Mono<UpsertUserServiceProfileSeriviceAggregator> doStuff(UpsertUserServiceProfileSeriviceAggregator aggregator) {
        return Mono.just(aggregator);
    }

    private Mono<PostUserResponse> buildResponse(UpsertUserServiceProfileSeriviceAggregator aggregator) {

        Mono<PostUserResponse> processed = null;
        try {
            String formattedName = aggregator.user.getUserName().name().toUpperCase();

            processed = Mono.just(
                    new PostUserResponse(
                            aggregator.user.getUserId().uuid().toString(),
                            formattedName,
                            aggregator.user.getUserPassword().password(),
                            "PROCESSED"));
        } catch (Exception e) {
            System.out.println("## ERROR building response");
            System.out.println(e);
        }

        return processed;
    }

    @Builder
    public record UpsertUserServiceProfileSeriviceAggregator(
            @With User user
    ) {
    }
}
