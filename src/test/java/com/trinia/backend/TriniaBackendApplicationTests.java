package com.trinia.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "java.awt.headless=false")
class TriniaBackendApplicationTests {

    static {
        System.setProperty("java.awt.headless", "false");
    }
    
    @Test
        void contextLoads() {
    }

}
