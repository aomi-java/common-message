package tech.aomi.common.message;

import tech.aomi.common.message.entity.RequestMessage;
import tech.aomi.common.message.exception.MessageVerifyException;

import java.time.Duration;

/**
 * 报文重放保护：timestamp 时间窗 + randomString 一次性 nonce。
 *
 * <p>放在 common-message 里，所有使用该报文协议的服务端（core、gateway 等）可以共用同一套规则；
 * nonce 存储由各服务端通过 {@link ReplayNonceStore} 提供（例如 Redis），客户端不需要。</p>
 */
public class MessageReplayProtection {

    private static final Duration DEFAULT_WINDOW = Duration.ofMinutes(5);
    private static final Duration DEFAULT_NONCE_TTL = Duration.ofMinutes(10);

    private final Duration window;
    private final Duration nonceTtl;
    private final ReplayNonceStore nonceStore;

    public MessageReplayProtection(ReplayNonceStore nonceStore) {
        this(DEFAULT_WINDOW, DEFAULT_NONCE_TTL, nonceStore);
    }

    public MessageReplayProtection(Duration window, Duration nonceTtl, ReplayNonceStore nonceStore) {
        this.window = window;
        this.nonceTtl = nonceTtl;
        this.nonceStore = nonceStore;
    }

    public void check(RequestMessage message) {
        Long timestamp = message.getTimestamp();
        if (timestamp == null || Math.abs(System.currentTimeMillis() - timestamp) > window.toMillis()) {
            throw new MessageVerifyException("请求时间戳无效");
        }

        if (nonceStore == null) {
            return;
        }

        String clientId = message.getClientId();
        String randomString = message.getRandomString();
        if (clientId == null || clientId.isBlank() || randomString == null || randomString.isBlank()) {
            throw new MessageVerifyException("clientId/randomString 不能为空");
        }

        if (!nonceStore.tryAcquire(clientId, randomString, nonceTtl)) {
            throw new MessageVerifyException("重复请求");
        }
    }
}
