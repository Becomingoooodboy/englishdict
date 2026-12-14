package com.englishdict.importer;

import java.nio.file.Path;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/** 独立修复旧批次中的 ECDICT 多义项拆分，不触发普通词库导入。 */
@Component
public class EcdictSenseRepairRunner implements ApplicationRunner {
    private final Environment environment;
    private final EcdictCsvImportService importService;

    public EcdictSenseRepairRunner(Environment environment, EcdictCsvImportService importService) {
        this.environment = environment;
        this.importService = importService;
    }

    @Override
    public void run(ApplicationArguments arguments) throws Exception {
        String configuredPath = environment.getProperty("app.import.ecdict-repair-file", "");
        if (configuredPath.isBlank()) return;

        EcdictCsvImportService.RepairSummary summary =
                importService.repairExistingSenses(Path.of(configuredPath));
        System.out.printf("ECDICT 释义回填完成：读取 %d 行，匹配 %d 个词条，更新 %d 条、补入 %d 条释义；%d 条因顺序被其他来源占用而保留。%n",
                summary.rowsRead(), summary.entriesMatched(), summary.sensesUpdated(),
                summary.sensesInserted(), summary.protectedSenseConflicts());
    }
}