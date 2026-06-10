//package com.mtgr.pollreactivebackend.usecases.get_costumes.application;
//
//import com.mtgr.pollreactivebackend.domain.models.user.User;
//import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserAlias;
//import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserId;
//import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserName;
//import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserPassword;
//import com.mtgr.pollreactivebackend.domain.persistence.UserRepository;
//import com.mtgr.pollreactivebackend.usecases.get_costumes.rest.GetCostumesResponse;
//import lombok.Builder;
//import lombok.With;
//import org.springframework.stereotype.Service;
//import reactor.core.publisher.Mono;
//
//@Service
//public class GetCostumesService {
//
//    private final UserRepository repository;
//
//    public GetCostumesService(UserRepository repository) {
//        this.repository = repository;
//    }
//
//    public Mono<GetCostumesResponse> upsertProfile(GetCostumesCommand command) {
//        //validate data
//        //save data into database
//        //build result
//
//        return buildAggregator(command)
//                .flatMap(this::saveData)
//                .flatMap(this::doStuff)
//                .flatMap(this::buildResponse);
//    }
//
//    private Mono<UpsertUserServiceProfileSeriviceAggregator> buildAggregator(GetCostumesCommand command) {
//        System.out.println(command);
//
//        User userProfile = User.builder()
//                .userId(UserId.random())  // ← siempre el back
//                .userName(UserName.of(command.name()))
//                .userAlias(UserAlias.of(command.alias()))
//                .userPassword(UserPassword.of(command.password()))
//                .build();
//
//        return Mono.just(UpsertUserServiceProfileSeriviceAggregator.builder()
//                .user(userProfile)
//                .build());
//    }
//
//    private Mono<UpsertUserServiceProfileSeriviceAggregator> saveData(UpsertUserServiceProfileSeriviceAggregator aggregator) {
//        return repository.save(aggregator.user)
//                .map(aggregator::withSavedUser);
//    }
//
//    private Mono<UpsertUserServiceProfileSeriviceAggregator> doStuff(UpsertUserServiceProfileSeriviceAggregator aggregator) {
//        return Mono.just(aggregator);
//    }
//
//    private Mono<GetCostumesResponse> buildResponse(UpsertUserServiceProfileSeriviceAggregator aggregator) {
//        return Mono.just(
//                new GetCostumesResponse(
//                        aggregator.savedUser.getUserId().uuid().toString(),
//                        aggregator.savedUser.getUserName().name(),
//                        aggregator.savedUser.getUserAlias().alias(),
//                        aggregator.savedUser.getUserPassword().password()));
//    }
//
//    @Builder
//    public record UpsertUserServiceProfileSeriviceAggregator(
//            @With User user,
//            @With User savedUser
//    ) {
//    }
//}
