package com.ruoyi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * 启动程序
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("          __                 __                                                                   _____     .__   \n" +
                "  _______/  |______ ________/  |_ __ ________     ________ __   ____  ____  ____   ______ _______/ ____\\_ __|  |  \n" +
                " /  ___/\\   __\\__  \\\\_  __ \\   __\\  |  \\____ \\   /  ___/  |  \\_/ ___\\/ ___\\/ __ \\ /  ___//  ___/\\   __\\  |  \\  |  \n" +
                " \\___ \\  |  |  / __ \\|  | \\/|  | |  |  /  |_> >  \\___ \\|  |  /\\  \\__\\  \\__\\  ___/ \\___ \\ \\___ \\  |  | |  |  /  |__\n" +
                "/____  > |__| (____  /__|   |__| |____/|   __/  /____  >____/  \\___  >___  >___  >____  >____  > |__| |____/|____/\n" +
                "     \\/            \\/                  |__|          \\/            \\/    \\/    \\/     \\/     \\/                   ");
    }
}
