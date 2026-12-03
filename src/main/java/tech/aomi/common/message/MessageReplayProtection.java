package tech.aomi.common.message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger LOGGER = LoggerFactory.getLogger(MessageReplayProtection.class);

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
        long now = System.currentTimeMillis();
        if (timestamp == null || Math.abs(now - timestamp) > window.toMillis()) {
            LOGGER.warn("报文时间戳无效: clientId={}, timestamp={}, now={}, windowMs={}",
                    message.getClientId(), timestamp, now, window.toMillis());
            throw new MessageVerifyException("请求时间戳无效");
        }

        if (nonceStore == null) {
            return;
        }

        String clientId = message.getClientId();
        String randomString = message.getRandomString();
        if (clientId == null || clientId.isBlank() || randomString == null || randomString.isBlank()) {
            LOGGER.warn("报文 clientId/randomString 缺失: clientId={}, randomString={}", clientId, randomString);
            throw new MessageVerifyException("clientId/randomString 不能为空");
        }

        if (!nonceStore.tryAcquire(clientId, randomString, nonceTtl)) {
            LOGGER.warn("报文重复请求: clientId={}, randomString={}", clientId, randomString);
            throw new MessageVerifyException("重复请求");
        }
    }
}
