package com.xkcoding.actuator;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(properties = "spring.security.user.password=local-smoke-test")
public class SpringBootDemoActuatorApplicationTests {

    @Test
    public void contextLoads() {
    }

}
