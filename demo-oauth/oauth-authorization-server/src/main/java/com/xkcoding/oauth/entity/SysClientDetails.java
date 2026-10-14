package com.xkcoding.oauth.entity;

import lombok.Data;

import jakarta.persistence.*;

/**
 * 客户端信息.
 * 这里实现了 ClientDetails 接口
 * 个人建议不应该在实体类里面写任何逻辑代码
 * 而为了避免实体类耦合严重不应该去实现这个接口的
 * 但是这里为了演示和 {@link SysUser} 不同的方式，所以就选择实现这个接口了
 * 另一种方式是写一个方法将它转化为默认实现 {@link BaseClientDetails} 比较好一点并且简单很多
 *
 * @author <a href="https://echocow.cn">EchoCow</a>
 * @date 2020-01-06 12:54
 */
@Data
@Table
@Entity
public class SysClientDetails {

    /**
     * 主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * client id
     */
    private String clientId;

    /**
     * client 密钥
     */
    private String clientSecret;

    /**
     * 资源服务器名称
     */
    private String resourceIds;

    /**
     * 授权域
     */
    private String scopes;

    /**
     * 授权类型
     */
    private String grantTypes;

    /**
     * 重定向地址，授权码时必填
     */
    private String redirectUrl;

    /**
     * 授权信息
     */
    private String authorizations;

    /**
     * 授权令牌有效时间
     */
    private Integer accessTokenValiditySeconds;

    /**
     * 刷新令牌有效时间
     */
    private Integer refreshTokenValiditySeconds;

    /**
     * 自动授权请求域
     */
    private String autoApproveScopes;

}
