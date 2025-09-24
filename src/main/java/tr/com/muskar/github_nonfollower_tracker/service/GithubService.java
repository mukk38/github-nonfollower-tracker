package tr.com.muskar.github_nonfollower_tracker.service;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.util.function.Tuple3;
import reactor.util.function.Tuples;
import java.util.*;
import org.slf4j.Logger;


@Service
public class GithubService {

    private static final Logger log = LoggerFactory.getLogger(GithubService.class);

    private final WebClient webClient;

    public GithubService(@Value("${github.api.base:https://api.github.com}") String baseUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.USER_AGENT, "gh-nonfollower-tracker")
                .build();
    }

    private String normalizeToken(String token) {
        if (token == null) return null;
        token = token.trim();
        if (token.isEmpty()) return null;
        return token.startsWith("Bearer ") ? token : "Bearer " + token;
    }

    private Flux<String> fetchPagedList(String path, String username, String token) {
        final int perPage = 100;
        final String authHeader = normalizeToken(token);

        return Flux.range(1, 50)
                .concatMap(page ->
                        webClient.get()
                                .uri(uriBuilder -> uriBuilder
                                        .path(path)
                                        .queryParam("per_page", perPage)
                                        .queryParam("page", page)
                                        .build(username))
                                .headers(h -> {
                                    if (authHeader != null) h.set(HttpHeaders.AUTHORIZATION, authHeader);
                                })
                                // toEntityList ile hem body hem header'ı alıyoruz
                                .exchangeToMono(response -> {
                                    if (response.statusCode().is2xxSuccessful()) {
                                        return response.toEntityList(Map.class)
                                                .map(entity -> Tuples.of(page, entity.getBody(), entity.getHeaders()));
                                    } else {
                                        // hata durumunda boş liste dön ve logla
                                        log.warn("GitHub request returned non-2xx: {} for page {}", response.statusCode(), page);
                                        return response.bodyToMono(String.class)
                                                .defaultIfEmpty("")
                                                .map(body -> Tuples.of(page, Collections.<Map<String,Object>>emptyList(), response.headers().asHttpHeaders()));
                                    }
                                })
                )
                .takeWhile(tuple -> tuple.getT2() != null && !tuple.getT2().isEmpty())
                .doOnNext(tuple -> {
                    List<Map<String,Object>> list = (List<Map<String, Object>>) tuple.getT2();
                    String remain = tuple.getT3().getFirst("X-RateLimit-Remaining");
                    String reset = tuple.getT3().getFirst("X-RateLimit-Reset");
                    log.info("Fetched page {} -> size={} ; X-RateLimit-Remaining={} X-RateLimit-Reset={}", tuple.getT1(),
                            list == null ? 0 : list.size(), remain, reset);
                })
                .flatMap(tuple -> Flux.fromIterable(tuple.getT2()))
                .map(item -> Objects.toString(item.get("login"), null))
                .filter(Objects::nonNull);
    }

    public Flux<String> fetchFollowers(String username, String token) {
        return fetchPagedList("/users/{user}/followers", username, token);
    }

    public Flux<String> fetchFollowing(String username, String token) {
        return fetchPagedList("/users/{user}/following", username, token);
    }

    public Flux<String> findNonFollowers(String username, String token) {
        Flux<String> followingFlux = fetchFollowing(username, token).cache();
        Flux<String> followersFlux = fetchFollowers(username, token).cache();

        return followingFlux
                .collectList()
                .zipWith(followersFlux.collectList())
                .flatMapMany(tuple -> {
                    List<String> following = tuple.getT1();
                    Set<String> followers = new HashSet<>(tuple.getT2());
                    log.info("Total following={}, total followers={}", following.size(), followers.size());
                    return Flux.fromIterable(following)
                            .filter(user -> !followers.contains(user));
                });
    }
}
