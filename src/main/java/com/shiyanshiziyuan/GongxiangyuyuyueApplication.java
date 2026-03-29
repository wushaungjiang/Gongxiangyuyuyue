package com.shiyanshiziyuan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 高校实验室资源共享与预约管理平台启动类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@SpringBootApplication
public class GongxiangyuyuyueApplication {

    public static void main(String[] args) {
        SpringApplication.run(GongxiangyuyuyueApplication.class, args);
        System.out.println("====================================");
       System.out.println("高校实验室资源共享与预约管理平台启动成功！");
        System.out.println("====================================");
    }

}