package com.xkcoding.upload;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(properties = {
        "qiniu.accessKey=test-only-access-key",
        "qiniu.secretKey=test-only-secret-key",
        "qiniu.bucket=test-only-bucket",
        "qiniu.prefix=https://example.test/",
        "spring.servlet.multipart.location=${java.io.tmpdir}/spring-boot-demo-upload-tests"
})
public class SpringBootDemoUploadApplicationTests {

    @Test
    public void contextLoads() {
    }

}
