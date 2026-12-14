package com.englishdict.importer;

import java.nio.file.Path;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class EcdictCsvImportRunner implements ApplicationRunner {
    private final Environment environment;
    private final EcdictCsvImportService importService;

    public EcdictCsvImportRunner(Environment environment, EcdictCsvImportService importService) {
        this.environment = environment;
        this.importService = importService;
    }

    @Override
    public void run(ApplicationArguments arguments) throws Exception {
        String configuredPath = environment.getProperty("app.import.ecdict-file", "");
        String repairPath = environment.getProperty("app.import.ecdict-repair-file", "");
        if (!configuredPath.isBlank() && !repairPath.isBlank()) {
            throw new IllegalArgumentException("普通导入与释义回填不能同时运行，请只设置其中一个 CSV 参数。");
        }
        if (configuredPath.isBlank()) return;

        EcdictCsvImportService.ImportSummary summary = importService.importFile(Path.of(configuredPath));
        if (summary.alreadyPublished()) {
            System.out.println("该 ECDICT 文件校验和已导入并发布，跳过重复导入。SHA-256: " + summary.checksum());
            return;
        }
        System.out.printf("ECDICT 导入完成：读取 %d 行，新增 %d 个词条、%d 条释义。SHA-256: %s%n",
                summary.rowsRead(), summary.wordsImported(), summary.sensesImported(), summary.checksum());
    }
}