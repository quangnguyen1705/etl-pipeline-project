package com.fredericknguyen.etl.job;

import com.fredericknguyen.etl.model.dto.ColumnMappingDTO;
import com.fredericknguyen.etl.service.EtlService;
import com.fredericknguyen.etl.config.ApplicationContextProvider;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@DisallowConcurrentExecution // Rất quan trọng: Ngăn 2 lần chạy của cùng 1 job đè lên nhau nếu lần 1 chưa xong
public class DynamicEtlJob implements Job {

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        JobDataMap dataMap = context.getJobDetail().getJobDataMap();
        
        String targetTable = dataMap.getString("targetTable");
        log.info("🚀 Quartz Job started for table: {}", targetTable);

        try {
            // Lấy EtlService từ ApplicationContext
            EtlService etlService = ApplicationContextProvider.getBean(EtlService.class);

            // Trích xuất dữ liệu cấu hình từ JobDataMap
            String sourceUrl = dataMap.getString("sourceUrl");
            String user = dataMap.getString("user");
            String pass = dataMap.getString("pass");
            String sourceTable = dataMap.getString("sourceTable");
            @SuppressWarnings("unchecked")
            List<ColumnMappingDTO> mappings = (List<ColumnMappingDTO>) dataMap.get("mappings");

            // Thực thi tiến trình ETL chính
            etlService.executeEtlProcess(sourceUrl, user, pass, sourceTable, targetTable, mappings);

            log.info("✅ Quartz Job finished successfully for table: {}", targetTable);
        } catch (Exception e) {
            log.error("❌ Error executing ETL Job for table {}: {}", targetTable, e.getMessage());
            throw new JobExecutionException(e);
        }
    }
}