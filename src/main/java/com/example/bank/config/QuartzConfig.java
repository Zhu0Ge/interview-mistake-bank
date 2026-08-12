package com.example.bank.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.TriggerBuilder;
import org.quartz.Trigger;

import com.example.bank.job.ReviewDailyJob;

@Configuration
public class QuartzConfig {

    @Bean
    public JobDetail reviewDailyJobDetail() {
        return JobBuilder.newJob(ReviewDailyJob.class)
                .withIdentity("reviewDailyJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger reviewDailyTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(reviewDailyJobDetail())
                .withIdentity("reviewDailyTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 0 * * ?"))
                .build();
    }
}
