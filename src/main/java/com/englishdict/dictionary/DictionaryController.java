package com.englishdict.dictionary;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/v1/dictionary")
public class DictionaryController {
    private final DictionaryService service;

    public DictionaryController(DictionaryService service) {
        this.service = service;
    }

    @GetMapping("/suggestions")
    public List<DictionaryMapper.SuggestionRow> suggestions(
            @RequestParam String q, @RequestParam(defaultValue = "8") int limit) {
        return service.suggestions(q, limit);
    }

    @GetMapping("/lookup")
    public DictionaryService.EntryDetail lookup(@RequestParam String q) {
        var result = service.lookup(q);
        if (result == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "未找到该词条");
        return result;
    }

    @GetMapping("/entries/{id}")
    public DictionaryService.EntryDetail detail(@PathVariable long id) {
        var result = service.detail(id, null);
        if (result == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "未找到该词条");
        return result;
    }
}
