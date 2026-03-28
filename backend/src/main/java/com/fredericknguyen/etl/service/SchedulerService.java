package com.fredericknguyen.etl.service;

import com.fredericknguyen.etl.job.DynamicEtlJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class SchedulerService {

    private static final String ETL_GROUP = "ETL_GROUP";

    private final Scheduler scheduler;

    /**
     * Đăng ký một Job ETL mới vào Quartz
     */
    public void scheduleETLJob(String targetTable, String cronExpression, Map<String, Object> params) throws SchedulerException {
        
        String jobKeyName = "Job_" + targetTable;
        String triggerKeyName = "Trigger_" + targetTable;

        // 1. Tạo JobDataMap để truyền tham số vào Job khi thực thi
        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put("sourceUrl", params.get("sourceUrl"));
        jobDataMap.put("user", params.get("user"));
        jobDataMap.put("pass", params.get("pass"));
        jobDataMap.put("sourceTable", params.get("sourceTable"));
        jobDataMap.put("targetTable", targetTable);
        jobDataMap.put("mappings", params.get("mappings")); // Truyền List<ColumnMappingDTO>

        // 2. Định nghĩa chi tiết Job
        JobDetail jobDetail = JobBuilder.newJob(DynamicEtlJob.class)
                .withIdentity(jobKeyName, ETL_GROUP)
                .withDescription("ETL Job for table: " + targetTable)
                .usingJobData(jobDataMap)
                .storeDurably() // Lưu trữ job ngay cả khi không có trigger nào liên kết
                .build();

        // 3. Tạo Trigger dựa trên biểu thức Cron (ví dụ: "0 0 2 * * ?")
        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(triggerKeyName, ETL_GROUP)
                .withSchedule(CronScheduleBuilder.cronSchedule(cronExpression)
                        .withMisfireHandlingInstructionDoNothing()) // Nếu lỡ giờ thì bỏ qua, đợi lần tới
                .build();

        // 4. Kiểm tra nếu Job đã tồn tại thì xóa cũ tạo mới (Update)
        if (scheduler.checkExists(JobKey.jobKey(jobKeyName, ETL_GROUP))) {
            scheduler.deleteJob(JobKey.jobKey(jobKeyName, ETL_GROUP));
            log.info("Updating existing job for table: {}", targetTable);
        }

        scheduler.scheduleJob(jobDetail, trigger);
        log.info("Successfully scheduled job: {} with cron: {}", jobKeyName, cronExpression);
    }

    /**
     * Tạm dừng một Job
     */
    public void pauseJob(String targetTable) throws SchedulerException {
        scheduler.pauseJob(JobKey.jobKey("Job_" + targetTable, ETL_GROUP));
        log.info("Paused job for table: {}", targetTable);
    }

    /**
     * Chạy lại một Job đang tạm dừng
     */
    public void resumeJob(String targetTable) throws SchedulerException {
        scheduler.resumeJob(JobKey.jobKey("Job_" + targetTable, ETL_GROUP));
        log.info("Resumed job for table: {}", targetTable);
    }

    /**
     * Xóa hoàn toàn một Job (Dùng khi người dùng xóa Pipeline)
     */
    public void deleteJob(String targetTable) throws SchedulerException {
        scheduler.deleteJob(JobKey.jobKey("Job_" + targetTable, ETL_GROUP));
        log.info("Deleted job for table: {}", targetTable);
    }
}
