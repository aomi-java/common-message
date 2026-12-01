package tech.aomi.common.message.entity;

import org.junit.jupiter.api.Test;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 服务端从 query string 拿到的值已经被容器解码过一次。
 * 客户端可能 encode 一次（新客户端/PHP）或两次（老 Java/Node 客户端），两种都要兼容。
 */
class RequestMessageTest {

    private static final String PAYLOAD = "abc+def/ghi==";
    private static final String TRK = "trk+a/b==";
    private static final String SIGN = "sig+n/ature==";

    @Test
    void singleEncodedValuesAreUsedAsIs() {
        RequestMessage message = new RequestMessage(args(PAYLOAD, TRK, SIGN));

        assertEquals(PAYLOAD, message.getPayload());
        assertEquals(TRK, message.getTrk());
        assertEquals(SIGN, message.getSign());
    }

    @Test
    void doubleEncodedValuesAreDecodedOnce() {
        RequestMessage message = new RequestMessage(args(
                encode(PAYLOAD),
                encode(TRK),
                encode(SIGN)
        ));

        assertEquals(PAYLOAD, message.getPayload());
        assertEquals(TRK, message.getTrk());
        assertEquals(SIGN, message.getSign());
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static Map<String, String> args(String payload, String trk, String sign) {
        Map<String, String> args = new HashMap<>();
        args.put("clientId", "C001");
        args.put("trk", trk);
        args.put("timestamp", "1700000000000");
        args.put("randomString", "abc123");
        args.put("payload", payload);
        args.put("charset", "UTF-8");
        args.put("signType", "RSA");
        args.put("sign", sign);
        return args;
    }
}
