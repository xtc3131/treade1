package org.example.springboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.awt.*;
import java.awt.TrayIcon.MessageType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Random;

@SpringBootApplication
@EnableScheduling
public class SpringbootApplication {



    public static void main(String[] args) {

        showStartupAnimation();


        SpringApplication.run(SpringbootApplication.class, args);

    }
    
    /**
     * 控制台加载动画
     */
    private static void showStartupAnimation() {
        String[] frames = {
            "🌑", "🌒", "🌓", "🌔", "🌕", "🌖", "🌗", "🌘"
        };
        System.out.println("\n  ⏳ 系统正在启动...\n");
        try {
            for (int i = 0; i < 16; i++) {
                System.out.print("\r  " + frames[i % frames.length] + " 加载中 " + getProgressBar(i, 16) + " " + (i * 100 / 16) + "%");
                Thread.sleep(80);
            }
            System.out.println("\r  系统已就绪!!！                              \n");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * 生成进度条
     */
    private static String getProgressBar(int current, int total) {
        int filled = (current * 20) / total;
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < 20; i++) {
            bar.append(i < filled ? "█" : "░");
        }
        bar.append("]");
        return bar.toString();
    }

    


}
