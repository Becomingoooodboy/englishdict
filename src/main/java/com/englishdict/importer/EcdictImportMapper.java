package com.englishdict.importer;

import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EcdictImportMapper {
    Long findSourceId(@Param("name") String name);
    int insertSource(SourceInsert row);
    BatchRow findBatch(@Param("sourceId") long sourceId, @Param("sourceVersion") String sourceVersion);
    int insertBatch(BatchInsert row);
    int updateBatchStatus(@Param("id") long id, @Param("status") String status);

    long maxSourceId();
    long maxBatchId();
    long maxEntryId();
    long maxPronunciationId();
    long maxSenseId();
    long maxWordFormId();

    List<String> existingWords(@Param("words") Collection<String> words);
    List<EntryMatch> existingEcdictEntries(@Param("sourceId") long sourceId,
                                           @Param("words") Collection<String> words);
    List<SenseMatch> existingSenses(@Param("entryIds") Collection<Long> entryIds);
    int insertEntries(@Param("rows") List<EntryInsert> rows);
    int insertPronunciations(@Param("rows") List<PronunciationInsert> rows);
    int insertSenses(@Param("rows") List<SenseInsert> rows);
    int updateSenses(@Param("rows") List<SenseUpdate> rows);
    int insertWordForms(@Param("rows") List<WordFormInsert> rows);
    int insertMetadata(@Param("rows") List<MetadataInsert> rows);

    record SourceInsert(long id, String name, String sourceUrl, String licenseName,
                        String licenseUrl, String attribution, String cachePolicy) {}
    record BatchInsert(long id, long sourceId, String sourceVersion, String checksum, String status) {}
    record BatchRow(long id, String status) {}
    record EntryMatch(long id, String normalizedHeadword, String entryType) {}
    record SenseMatch(long id, long entryId, int senseOrder, long sourceId) {}
    record SenseUpdate(long id, String partOfSpeech, String glossZh, String definitionEn,
                       String usageLabel, String sourceRef) {}
    record EntryInsert(long id, String headword, String normalizedHeadword, String entryType,
                       long sourceId, long importBatchId) {}
    record PronunciationInsert(long id, long entryId, String accent, String ipa,
                               String audioUrl, Long audioSourceId, int sortOrder) {}
    record SenseInsert(long id, long entryId, String partOfSpeech, int senseOrder,
                       String glossZh, String definitionEn, String usageLabel,
                       long sourceId, String sourceRef) {}
    record WordFormInsert(long id, long entryId, String form, String normalizedForm, String formType) {}
    record MetadataInsert(long entryId, long sourceId, long importBatchId, String posData,
                          Integer collinsRank, Boolean oxfordCore, String tags,
                          Integer bncRank, Integer frqRank, String detailText) {}
}