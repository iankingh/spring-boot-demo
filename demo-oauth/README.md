# spring-boot-demo-oauth

> [!WARNING]
> `oauth-authorization-server/src/main/resources/oauth2.jks` 包含 JWT 签名私钥和已过期的自签名证书，只是为了保留历史 demo 的本机测试 fixture。源码中的密码是公开的 demo 值；不得用于正式 token、真实账号或任何部署环境。需要新本机 key store 时，请依照根目录的 [`SECURITY.md`](../SECURITY.md) 生成，不要覆盖 tracked fixture。

此聚合模组包含 OAuth authorization server 与 resource server。authorization server 的完整示例与测试说明见 [`oauth-authorization-server/README.adoc`](oauth-authorization-server/README.adoc)。

## Spring Boot 4 OAuth flow

The authorization server uses Spring Authorization Server managed by the
Spring Boot 4.1.1 BOM; the resource server validates JWTs through its JWK Set
endpoint. The public `oauth2` client uses authorization code, refresh tokens,
and mandatory PKCE. The deprecated resource-owner-password grant and legacy
`OAuth2RestTemplate` tests have been removed.

Run the module checks from the repository root:

```sh
mvn -pl demo-oauth/oauth-authorization-server,demo-oauth/oauth-resource-server -am test
```

The authorization-server signing key and database credentials are required
through environment variables. The tracked `oauth2.jks` is an expired,
publicly-passworded local test fixture only; the test profile uses it solely to
exercise key loading. Never use the fixture, its password, or the sample user
records outside isolated local tests. The resource server defaults to the local
authorization server's JWK URI; set `DEMO_OAUTH_JWK_SET_URI` when running the
services at different addresses. This teaching sample is not production-ready;
see the root [`SECURITY.md`](../SECURITY.md).

The password grant is intentionally unsupported. Modern OAuth clients should
use authorization code with PKCE as described by the
[Spring Authorization Server reference](https://docs.spring.io/spring-authorization-server/reference/)
and [RFC 9700](https://www.rfc-editor.org/rfc/rfc9700.html).
