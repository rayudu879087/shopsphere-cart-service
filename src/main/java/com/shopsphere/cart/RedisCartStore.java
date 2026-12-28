package com.shopsphere.cart;

import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisCredentials;
import io.lettuce.core.RedisCredentialsProvider;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.sync.RedisCommands;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.signer.Aws4Signer;
import software.amazon.awssdk.auth.signer.params.Aws4SignerParams;
import software.amazon.awssdk.http.SdkHttpFullRequest;
import software.amazon.awssdk.http.SdkHttpMethod;
import software.amazon.awssdk.regions.Region;

@Service
@ConditionalOnProperty(name = "shopsphere.redis.enabled", havingValue = "true")
class RedisCartStore implements CartStore {
    private final RedisCommands<String, String> commands;

    RedisCartStore(@Value("${shopsphere.redis.host}") String host,
                   @Value("${shopsphere.redis.port}") int port,
                   @Value("${shopsphere.redis.username}") String username,
                   @Value("${shopsphere.redis.replication-group-id}") String replicationGroupId,
                   @Value("${shopsphere.redis.tls}") boolean tls,
                   @Value("${shopsphere.redis.region}") String region) {
        RedisURI uri = RedisURI.builder()
                .withHost(host)
                .withPort(port)
                .withSsl(tls)
                .withAuthentication(new IamCredentials(username, replicationGroupId, region))
                .build();
        this.commands = RedisClient.create(uri).connect().sync();
    }

    @Override
    public Map<String, Integer> get(String userId) {
        Map<String, String> raw = commands.hgetall(key(userId));
        Map<String, Integer> items = new HashMap<>();
        raw.forEach((product, quantity) -> items.put(product, Integer.valueOf(quantity)));
        return items;
    }

    @Override
    public Map<String, Integer> add(String userId, String productId, int quantity) {
        commands.hincrby(key(userId), productId, quantity);
        return get(userId);
    }

    @Override
    public Map<String, Integer> update(String userId, String productId, int quantity) {
        commands.hset(key(userId), productId, Integer.toString(quantity));
        return get(userId);
    }

    @Override
    public Map<String, Integer> remove(String userId, String productId) {
        commands.hdel(key(userId), productId);
        return get(userId);
    }

    @Override
    public void clear(String userId) {
        commands.del(key(userId));
    }

    private static String key(String userId) {
        return "cart:" + userId;
    }

    static final class IamCredentials implements RedisCredentialsProvider {
        private final String username;
        private final String replicationGroupId;
        private final String region;

        IamCredentials(String username, String replicationGroupId, String region) {
            this.username = username;
            this.replicationGroupId = replicationGroupId;
            this.region = region;
        }

        @Override
        public Mono<RedisCredentials> resolveCredentials() {
            return Mono.fromCallable(() -> RedisCredentials.just(username, token()));
        }

        private String token() {
            SdkHttpFullRequest request = SdkHttpFullRequest.builder()
                    .method(SdkHttpMethod.GET)
                    .protocol("https")
                    .host(replicationGroupId)
                    .encodedPath("/")
                    .rawQueryParameters(Map.of(
                            "Action", java.util.List.of("connect"),
                            "User", java.util.List.of(username),
                            "X-Amz-Expires", java.util.List.of("900")))
                    .build();
            SdkHttpFullRequest signed = Aws4Signer.create().sign(request, Aws4SignerParams.builder()
                    .signingName("elasticache")
                    .signingRegion(Region.of(region))
                    .awsCredentials(DefaultCredentialsProvider.create().resolveCredentials())
                    .build());
            return signed.getUri().toString().substring("https://".length());
        }
    }
}
