package tr.com.muskar.github_nonfollower_tracker.controller;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tr.com.muskar.github_nonfollower_tracker.service.GithubService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/nonfollowers")
public class NonFollowerController {

    private final GithubService gitHubService;

    public NonFollowerController(GithubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    @GetMapping("/{username}")
    public Mono<Map<String, Object>> getNonFollowers(
            @PathVariable String username,
            @RequestHeader(value = "Authorization", required = false) String token) {

        Flux<String> nonFollowersFlux = gitHubService.findNonFollowers(username, token);

        return nonFollowersFlux.collectList()
                .map(nonFollowers -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("username", username);
                    result.put("count", nonFollowers.size());
                    result.put("nonFollowers", nonFollowers);
                    return result;
                });
    }
}
