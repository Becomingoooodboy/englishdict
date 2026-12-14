package com.englishdict.dictionary;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DictionaryMapper {
    Long findEntryId(@Param("normalized") String normalized);
    Long findFormEntryId(@Param("normalized") String normalized);
    EntryRow findEntry(@Param("id") long id);
    List<SuggestionRow> suggestions(@Param("normalized") String normalized, @Param("limit") int limit);
    List<PronunciationRow> pronunciations(@Param("entryId") long entryId);
    List<SenseRow> senses(@Param("entryId") long entryId);
    List<ExampleRow> examples(@Param("entryId") long entryId);

    record EntryRow(long id, String headword, String sourceName, String licenseName) {}
    record SuggestionRow(long entryId, String headword, String glossZh) {}
    record PronunciationRow(String accent, String ipa, String audioUrl) {}
    record SenseRow(long id, String partOfSpeech, int senseOrder, String glossZh, String definitionEn) {}
    record ExampleRow(long senseId, String sentenceEn, String translationZh, String translationKind) {}
}
