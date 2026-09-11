package tech.aomi.common.message.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;

/**
 * api 接口统一响应结构体
 */
@Getter
@Setter
@ToString
public class BaseMessage implements java.io.Serializable {

    @Serial
    private static final long serialVersionUID = -438851269823077679L;

    private Boolean success;

    /**
     * 请求处理状态
     */
    private String status;

    /**
     * 结果描述
     */
    private String describe;

    /**
     * 返回的数据
     */
    private Object payload;


    @JsonCreator
    public BaseMessage() {
    }

    @JsonProperty
    public Object getPayload() {
        return payload;
    }

    @JsonCreator
    public String getDescribe() {
        return describe;
    }

    @JsonCreator
    public String getStatus() {
        return status;
    }

    @JsonProperty
    public Boolean getSuccess() {
        return success;
    }

}
