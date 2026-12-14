package com.englishdict.importer;

import java.security.DigestInputStream;
import java.io.PushbackReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class EcdictCsvImportService {
    private static final int CHUNK_SIZE = 50;
    private static final Pattern SEARCHABLE_ENGLISH = Pattern.compile("[a-z][a-z' -]*[a-z]?");
    private static final String SOURCE_NAME = "ECDICT";
    private static final String SOURCE_URL = "https://github.com/skywind3000/ECDICT";
    private static final String LICENSE_URL = SOURCE_URL + "/blob/master/LICENSE";

    private final EcdictImportMapper mapper;
    private final TransactionTemplate transactionTemplate;

    public EcdictCsvImportService(EcdictImportMapper mapper, PlatformTransactionManager transactionManager) {
        this.mapper = mapper;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public ImportSummary importFile(Path csvFile) throws Exception {
        if (!Files.isRegularFile(csvFile)) {
            throw new IllegalArgumentException("找不到 ECDICT CSV 文件：" + csvFile);
        }

        String checksum = sha256(csvFile);
        String sourceVersion = "sha256:" + checksum;
        ImportState state = Objects.requireNonNull(transactionTemplate.execute(status ->
                ensureSourceAndBatch(checksum, sourceVersion)));
        if (state.alreadyPublished()) {
            return new ImportSummary(0, 0, 0, checksum, true);
        }

        Counters counters = new Counters(
                mapper.maxEntryId() + 1,
                mapper.maxPronunciationId() + 1,
                mapper.maxSenseId() + 1,
                mapper.maxWordFormId() + 1
        );

        try {
            CSVFormat format = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setIgnoreEmptyLines(true)
                    .build();

            try (Reader fileReader = Files.newBufferedReader(csvFile, StandardCharsets.UTF_8);
                 PushbackReader reader = new PushbackReader(fileReader, 1)) {
                int firstCharacter = reader.read();
                if (firstCharacter != 0xFEFF && firstCharacter != -1) reader.unread(firstCharacter);

                try (CSVParser parser = format.parse(reader)) {
                    if (parser.getHeaderMap() == null || !parser.getHeaderMap().containsKey("word")) {
                        throw new IllegalArgumentException("CSV 缺少必需的 word 列，请使用 ECDICT 原始 CSV。");
                    }

                    List<Candidate> chunk = new ArrayList<>(CHUNK_SIZE);
                    for (CSVRecord record : parser) {
                        counters.rowsRead++;
                        Candidate candidate = candidateFrom(record);
                        if (candidate != null) chunk.add(candidate);

                        if (chunk.size() >= CHUNK_SIZE) {
                            importChunk(chunk, state, counters);
                            chunk.clear();
                        }
                        if (counters.rowsRead % 10000 == 0) {
                            System.out.printf("ECDICT 读取 %d 行，已新增 %d 个词条。%n",
                                    counters.rowsRead, counters.wordsImported);
                        }
                    }
                    if (!chunk.isEmpty()) importChunk(chunk, state, counters);
                }
            }

            transactionTemplate.executeWithoutResult(status ->
                    mapper.updateBatchStatus(state.batchId(), "PUBLISHED"));
            return new ImportSummary(counters.rowsRead, counters.wordsImported,
                    counters.sensesImported, checksum, false);
        } catch (Exception exception) {
            transactionTemplate.executeWithoutResult(status ->
                    mapper.updateBatchStatus(state.batchId(), "FAILED"));
            throw exception;
        }
    }

    /**
     * 用修正后的 CSV 释义拆分规则回填已导入的 ECDICT 义项。
     * 只更新 ECDICT 来源记录，并补上缺失的 ECDICT 义项；不删除义项或例句。
     */
    public RepairSummary repairExistingSenses(Path csvFile) throws Exception {
        if (!Files.isRegularFile(csvFile)) {
            throw new IllegalArgumentException("找不到 ECDICT CSV 文件：" + csvFile);
        }
        Long sourceId = mapper.findSourceId(SOURCE_NAME);
        if (sourceId == null) {
            throw new IllegalStateException("数据库中找不到 ECDICT 来源，请先完成原 CSV 导入。");
        }

        RepairCounters counters = new RepairCounters(mapper.maxSenseId() + 1);
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .build();

        try (Reader fileReader = Files.newBufferedReader(csvFile, StandardCharsets.UTF_8);
             PushbackReader reader = new PushbackReader(fileReader, 1)) {
            int firstCharacter = reader.read();
            if (firstCharacter != 0xFEFF && firstCharacter != -1) reader.unread(firstCharacter);

            try (CSVParser parser = format.parse(reader)) {
                if (parser.getHeaderMap() == null || !parser.getHeaderMap().containsKey("word")) {
                    throw new IllegalArgumentException("CSV 缺少必需的 word 列，请使用 ECDICT 原始 CSV。");
                }

                List<Candidate> chunk = new ArrayList<>(CHUNK_SIZE);
                for (CSVRecord record : parser) {
                    counters.rowsRead++;
                    Candidate candidate = candidateFrom(record);
                    if (candidate != null) chunk.add(candidate);

                    if (chunk.size() >= CHUNK_SIZE) {
                        counters.add(repairChunk(chunk, sourceId, counters));
                        chunk.clear();
                    }
                    if (counters.rowsRead % 10000 == 0) {
                        System.out.printf("ECDICT 回填已读取 %d 行，匹配 %d 个词条，更新 %d 条、补入 %d 条释义。%n",
                                counters.rowsRead, counters.entriesMatched,
                                counters.sensesUpdated, counters.sensesInserted);
                    }
                }
                if (!chunk.isEmpty()) counters.add(repairChunk(chunk, sourceId, counters));
            }
        }

        return new RepairSummary(counters.rowsRead, counters.entriesMatched, counters.sensesUpdated,
                counters.sensesInserted, counters.protectedSenseConflicts);
    }

    private RepairResult repairChunk(List<Candidate> candidates, long sourceId, RepairCounters counters) {
        return Objects.requireNonNull(transactionTemplate.execute(status -> {
            LinkedHashMap<String, Candidate> uniqueCandidates = new LinkedHashMap<>();
            for (Candidate candidate : candidates) {
                uniqueCandidates.putIfAbsent(entryKey(candidate), candidate);
            }

            List<String> words = uniqueCandidates.values().stream()
                    .map(Candidate::normalizedWord).distinct().toList();
            if (words.isEmpty()) return new RepairResult(0, 0, 0, 0);

            Map<String, EcdictImportMapper.EntryMatch> entriesByKey = new LinkedHashMap<>();
            for (EcdictImportMapper.EntryMatch entry : mapper.existingEcdictEntries(sourceId, words)) {
                entriesByKey.put(entry.normalizedHeadword() + "|" + entry.entryType(), entry);
            }
            if (entriesByKey.isEmpty()) return new RepairResult(0, 0, 0, 0);

            List<Long> entryIds = entriesByKey.values().stream()
                    .map(EcdictImportMapper.EntryMatch::id).distinct().toList();
            Map<Long, Map<Integer, EcdictImportMapper.SenseMatch>> sensesByEntry = new LinkedHashMap<>();
            for (EcdictImportMapper.SenseMatch sense : mapper.existingSenses(entryIds)) {
                sensesByEntry.computeIfAbsent(sense.entryId(), ignored -> new LinkedHashMap<>())
                        .putIfAbsent(sense.senseOrder(), sense);
            }

            List<EcdictImportMapper.SenseUpdate> updates = new ArrayList<>();
            List<EcdictImportMapper.SenseInsert> inserts = new ArrayList<>();
            int matchedEntries = 0;
            int protectedConflicts = 0;
            long nextSenseId = counters.nextSenseId;

            for (Candidate candidate : uniqueCandidates.values()) {
                EcdictImportMapper.EntryMatch entry = entriesByKey.get(entryKey(candidate));
                if (entry == null) continue;
                matchedEntries++;

                List<String> translations = lines(candidate.translation());
                List<String> definitions = lines(candidate.definition());
                int senseCount = Math.max(translations.size(), definitions.size());
                String partOfSpeech = inferPartOfSpeech(candidate.pos());
                Map<Integer, EcdictImportMapper.SenseMatch> existing = sensesByEntry
                        .getOrDefault(entry.id(), Map.of());

                for (int index = 0; index < senseCount; index++) {
                    int order = index + 1;
                    String gloss = index < translations.size()
                            ? clip(translations.get(index), 500)
                            : "暂无中文释义";
                    String definition = index < definitions.size()
                            ? clip(definitions.get(index), 1000)
                            : null;
                    EcdictImportMapper.SenseMatch existingSense = existing.get(order);

                    if (existingSense != null && existingSense.sourceId() == sourceId) {
                        updates.add(new EcdictImportMapper.SenseUpdate(
                                existingSense.id(), partOfSpeech, gloss, definition,
                                clip(nullable(candidate.pos()), 100), clip(candidate.word(), 500)));
                    } else if (existingSense == null) {
                        inserts.add(new EcdictImportMapper.SenseInsert(
                                nextSenseId++, entry.id(), partOfSpeech, order, gloss, definition,
                                clip(nullable(candidate.pos()), 100), sourceId, clip(candidate.word(), 500)));
                    } else {
                        // 该顺序已被其他来源占用，保留人工或其他词库义项，不覆盖也不制造顺序冲突。
                        protectedConflicts++;
                    }
                }
            }

            if (!updates.isEmpty()) mapper.updateSenses(updates);
            if (!inserts.isEmpty()) mapper.insertSenses(inserts);
            counters.nextSenseId = nextSenseId;
            return new RepairResult(matchedEntries, updates.size(), inserts.size(), protectedConflicts);
        }));
    }

    private String entryKey(Candidate candidate) {
        String entryType = candidate.normalizedWord().contains(" ") ? "PHRASE" : "WORD";
        return candidate.normalizedWord() + "|" + entryType;
    }
    private ImportState ensureSourceAndBatch(String checksum, String sourceVersion) {
        Long sourceId = mapper.findSourceId(SOURCE_NAME);
        if (sourceId == null) {
            long newSourceId = mapper.maxSourceId() + 1;
            mapper.insertSource(new EcdictImportMapper.SourceInsert(
                    newSourceId, SOURCE_NAME, SOURCE_URL, "MIT（ECDICT 仓库声明）", LICENSE_URL,
                    "ECDICT / skywind3000；保留署名，发布或再分发前核对数据来源条款",
                    "个人本地导入；再分发前复核许可"));
            sourceId = newSourceId;
        }

        EcdictImportMapper.BatchRow existing = mapper.findBatch(sourceId, sourceVersion);
        if (existing != null) {
            if ("PUBLISHED".equalsIgnoreCase(existing.status())) {
                return new ImportState(sourceId, existing.id(), true);
            }
            mapper.updateBatchStatus(existing.id(), "IMPORTING");
            return new ImportState(sourceId, existing.id(), false);
        }

        long batchId = mapper.maxBatchId() + 1;
        mapper.insertBatch(new EcdictImportMapper.BatchInsert(
                batchId, sourceId, sourceVersion, checksum, "IMPORTING"));
        return new ImportState(sourceId, batchId, false);
    }

    private void importChunk(List<Candidate> candidates, ImportState state, Counters counters) {
        transactionTemplate.executeWithoutResult(status -> {
            LinkedHashMap<String, Candidate> uniqueCandidates = new LinkedHashMap<>();
            for (Candidate candidate : candidates) {
                uniqueCandidates.putIfAbsent(candidate.normalizedWord(), candidate);
            }

            Collection<String> requestedWords = uniqueCandidates.keySet();
            Set<String> existing = requestedWords.isEmpty()
                    ? Set.of()
                    : new LinkedHashSet<>(mapper.existingWords(requestedWords));

            List<EcdictImportMapper.EntryInsert> entries = new ArrayList<>();
            List<EcdictImportMapper.PronunciationInsert> pronunciations = new ArrayList<>();
            List<EcdictImportMapper.SenseInsert> senses = new ArrayList<>();
            List<EcdictImportMapper.WordFormInsert> forms = new ArrayList<>();
            List<EcdictImportMapper.MetadataInsert> metadata = new ArrayList<>();

            for (Candidate candidate : uniqueCandidates.values()) {
                if (existing.contains(candidate.normalizedWord())) continue;

                long entryId = counters.nextEntryId++;
                String entryType = candidate.normalizedWord().contains(" ") ? "PHRASE" : "WORD";
                entries.add(new EcdictImportMapper.EntryInsert(
                        entryId, candidate.word(), candidate.normalizedWord(), entryType,
                        state.sourceId(), state.batchId()));

                if (!candidate.phonetic().isBlank() || candidate.audioUrl() != null) {
                    pronunciations.add(new EcdictImportMapper.PronunciationInsert(
                            counters.nextPronunciationId++, entryId, "GEN",
                            nullable(candidate.phonetic()), candidate.audioUrl(),
                            candidate.audioUrl() == null ? null : state.sourceId(), 1));
                }

                List<String> translations = lines(candidate.translation());
                List<String> definitions = lines(candidate.definition());
                int senseCount = Math.max(translations.size(), definitions.size());
                String partOfSpeech = inferPartOfSpeech(candidate.pos());
                for (int index = 0; index < senseCount; index++) {
                    String gloss = index < translations.size()
                            ? clip(translations.get(index), 500)
                            : "暂无中文释义";
                    String definition = index < definitions.size()
                            ? clip(definitions.get(index), 1000)
                            : null;
                    senses.add(new EcdictImportMapper.SenseInsert(
                            counters.nextSenseId++, entryId, partOfSpeech, index + 1, gloss,
                            definition, clip(nullable(candidate.pos()), 100),
                            state.sourceId(), clip(candidate.word(), 500)));
                    counters.sensesImported++;
                }

                Set<String> seenForms = new LinkedHashSet<>();
                for (FormCandidate form : forms(candidate.exchange(), candidate.normalizedWord())) {
                    if (seenForms.add(form.normalizedForm())) {
                        forms.add(new EcdictImportMapper.WordFormInsert(
                                counters.nextWordFormId++, entryId,
                                clip(form.form(), 120), clip(form.normalizedForm(), 120), form.formType()));
                    }
                }

                metadata.add(new EcdictImportMapper.MetadataInsert(
                        entryId, state.sourceId(), state.batchId(), clip(nullable(candidate.pos()), 200),
                        integerOrNull(candidate.collins()), booleanOrNull(candidate.oxford()),
                        clip(nullable(candidate.tags()), 500), integerOrNull(candidate.bnc()),
                        integerOrNull(candidate.frequency()), clip(nullable(candidate.detail()), 16000)));
                counters.wordsImported++;
            }

            if (!entries.isEmpty()) {
                mapper.insertEntries(entries);
                if (!pronunciations.isEmpty()) mapper.insertPronunciations(pronunciations);
                if (!senses.isEmpty()) mapper.insertSenses(senses);
                if (!forms.isEmpty()) mapper.insertWordForms(forms);
                mapper.insertMetadata(metadata);
            }
        });
    }

    private Candidate candidateFrom(CSVRecord record) {
        String word = field(record, "word");
        String normalized = word.toLowerCase(Locale.ROOT);
        if (word.isBlank() || word.length() > 120 || !SEARCHABLE_ENGLISH.matcher(normalized).matches()) return null;
        return new Candidate(word, normalized, field(record, "phonetic"), field(record, "definition"),
                field(record, "translation"), field(record, "pos"), field(record, "collins"),
                field(record, "oxford"), field(record, "tag"), field(record, "bnc"),
                field(record, "frq"), field(record, "exchange"), field(record, "detail"),
                validAudioUrl(field(record, "audio")));
    }

    private String field(CSVRecord record, String name) {
        if (!record.isMapped(name) || !record.isSet(name)) return "";
        return Objects.toString(record.get(name), "").trim();
    }

    private String validAudioUrl(String value) {
        if (value == null || value.isBlank()) return null;
        return value.matches("https?://[^\\s]+") ? clip(value, 500) : null;
    }

    private List<String> lines(String value) {
        if (value == null || value.isBlank()) return List.of();
        // ECDICT CSV 用字面量 \n 保存义项换行，先还原后拆分。
        String expanded = value.replace("\\r\\n", "\n")
                .replace("\\n", "\n")
                .replace("\\r", "\n");
        return java.util.Arrays.stream(expanded.split("\\R"))
                .map(String::trim).filter(line -> !line.isBlank()).toList();
    }

    private String inferPartOfSpeech(String pos) {
        if (pos == null || pos.isBlank()) return "unclassified";
        String[] items = pos.split("/");
        if (items.length != 1) return "unclassified";
        String code = items[0].split(":", 2)[0].trim().toLowerCase(Locale.ROOT);
        return switch (code) {
            case "n" -> "noun";
            case "v" -> "verb";
            case "a", "adj" -> "adjective";
            case "ad", "adv", "d", "r" -> "adverb";
            case "prep" -> "preposition";
            case "pron" -> "pronoun";
            case "conj" -> "conjunction";
            case "int" -> "interjection";
            case "num" -> "numeral";
            case "phr" -> "phrase";
            default -> "unclassified";
        };
    }

    private List<FormCandidate> forms(String exchange, String normalizedWord) {
        List<FormCandidate> result = new ArrayList<>();
        if (exchange == null || exchange.isBlank()) return result;
        for (String item : exchange.split("/")) {
            int separator = item.indexOf(':');
            if (separator <= 0 || separator == item.length() - 1) continue;
            String code = item.substring(0, separator).trim().toLowerCase(Locale.ROOT);
            String form = item.substring(separator + 1).trim();
            String normalized = form.toLowerCase(Locale.ROOT);
            if (form.isBlank() || form.length() > 120 || normalized.equals(normalizedWord)
                    || !SEARCHABLE_ENGLISH.matcher(normalized).matches()) continue;
            result.add(new FormCandidate(form, normalized, formType(code)));
        }
        return result;
    }

    private String formType(String code) {
        return switch (code) {
            case "p" -> "past";
            case "d" -> "past_participle";
            case "i" -> "present_participle";
            case "3" -> "third_person";
            case "r" -> "comparative";
            case "t" -> "superlative";
            case "s" -> "plural";
            case "0" -> "lemma";
            case "1" -> "lemma_form";
            default -> "ecdict_" + clip(code, 20);
        };
    }

    private Integer integerOrNull(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private Boolean booleanOrNull(String value) {
        if (value == null || value.isBlank()) return null;
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "1", "true", "yes", "y" -> true;
            case "0", "false", "no", "n" -> false;
            default -> null;
        };
    }

    private String nullable(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private String clip(String value, int maximumLength) {
        if (value == null || value.length() <= maximumLength) return value;
        return value.substring(0, maximumLength);
    }

    private String sha256(Path file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (var input = Files.newInputStream(file);
             var digestInput = new DigestInputStream(input, digest)) {
            digestInput.transferTo(java.io.OutputStream.nullOutputStream());
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private record Candidate(String word, String normalizedWord, String phonetic, String definition,
                             String translation, String pos, String collins, String oxford, String tags,
                             String bnc, String frequency, String exchange, String detail, String audioUrl) {}
    private record FormCandidate(String form, String normalizedForm, String formType) {}
    private record ImportState(long sourceId, long batchId, boolean alreadyPublished) {}
    private static final class Counters {
        private long nextEntryId;
        private long nextPronunciationId;
        private long nextSenseId;
        private long nextWordFormId;
        private long rowsRead;
        private long wordsImported;
        private long sensesImported;

        private Counters(long nextEntryId, long nextPronunciationId, long nextSenseId, long nextWordFormId) {
            this.nextEntryId = nextEntryId;
            this.nextPronunciationId = nextPronunciationId;
            this.nextSenseId = nextSenseId;
            this.nextWordFormId = nextWordFormId;
        }
    }

    public record RepairSummary(long rowsRead, long entriesMatched, long sensesUpdated,
                                long sensesInserted, long protectedSenseConflicts) {}
    private record RepairResult(long entriesMatched, long sensesUpdated, long sensesInserted,
                                long protectedSenseConflicts) {}
    private static final class RepairCounters {
        private long nextSenseId;
        private long rowsRead;
        private long entriesMatched;
        private long sensesUpdated;
        private long sensesInserted;
        private long protectedSenseConflicts;

        private RepairCounters(long nextSenseId) { this.nextSenseId = nextSenseId; }

        private void add(RepairResult result) {
            entriesMatched += result.entriesMatched();
            sensesUpdated += result.sensesUpdated();
            sensesInserted += result.sensesInserted();
            protectedSenseConflicts += result.protectedSenseConflicts();
        }
    }
    public record ImportSummary(long rowsRead, long wordsImported, long sensesImported,
                               String checksum, boolean alreadyPublished) {}
}