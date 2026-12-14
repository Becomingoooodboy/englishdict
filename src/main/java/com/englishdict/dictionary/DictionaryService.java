package com.englishdict.dictionary;

import java.text.Normalizer;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DictionaryService {
    private final DictionaryMapper mapper;

    public DictionaryService(DictionaryMapper mapper) {
        this.mapper = mapper;
    }

    public String normalize(String query) {
        if (query == null || query.isBlank() || query.length() > 80) {
            throw new IllegalArgumentException("请输入 1 至 80 个字符的英文单词或短语");
        }
        String normalized = Normalizer.normalize(query.trim(), Normalizer.Form.NFKC)
                .toLowerCase(java.util.Locale.ROOT).replaceAll("\\s+", " ");
        if (!normalized.matches("[a-z][a-z' -]*[a-z]?")) {
            throw new IllegalArgumentException("目前只支持英文单词或短语");
        }
        return normalized;
    }

    public List<DictionaryMapper.SuggestionRow> suggestions(String q, int limit) {
        return mapper.suggestions(normalize(q), Math.min(Math.max(limit, 1), 8));
    }

    public EntryDetail lookup(String q) {
        String normalized = normalize(q);
        Long id = mapper.findEntryId(normalized);
        if (id == null) id = mapper.findFormEntryId(normalized);
        return id == null ? null : detail(id, normalized);
    }

    public EntryDetail detail(long id, String matchedForm) {
        DictionaryMapper.EntryRow entry = mapper.findEntry(id);
        if (entry == null) return null;
        List<DictionaryMapper.ExampleRow> examples = mapper.examples(id);
        var senses = mapper.senses(id).stream().map(s -> new Sense(
                s.id(), s.partOfSpeech(), s.senseOrder(), s.glossZh(), s.definitionEn(),
                examples.stream().filter(e -> e.senseId() == s.id())
                        .map(e -> new Example(e.sentenceEn(), e.translationZh(), e.translationKind())).toList()
        )).toList();
        return new EntryDetail(entry.id(), entry.headword(), matchedForm,
                mapper.pronunciations(id), senses, new Source(entry.sourceName(), entry.licenseName()));
    }

    public record Example(String sentenceEn, String translationZh, String translationKind) {}
    public record Sense(long id, String partOfSpeech, int order, String glossZh,
                        String definitionEn, List<Example> examples) {}
    public record Source(String name, String license) {}
    public record EntryDetail(long id, String headword, String matchedForm,
                              List<DictionaryMapper.PronunciationRow> pronunciations,
                              List<Sense> senses, Source source) {}
}
