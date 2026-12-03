package tech.aomi.common.message;

import java.time.Duration;

/**
 * 报文 nonce 存储。服务端可以用 Redis 实现，客户端不需要实现。
 */
public interface ReplayNonceStore {

    /**
     * 在 ttl 内占用 clientId + randomString；已存在返回 false。
     */
    boolean tryAcquire(String clientId, String randomString, Duration ttl);
}
